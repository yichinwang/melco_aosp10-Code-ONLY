/************************************************************************
 *                                                                      *
 *            SXN_FRAGGED_BUFFER.C                                      *
 *            ====================                                      *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Implementation of buffer for store fragmented data                *
 *                                                                      *
************************************************************************/
#include "sxm_fragged_buffer.h"
#ifndef SDKFILES_STANDALONE_BUILD
#include <util/sxm_noname_internal.h>
#include "sxm_common_internal.h"
#else
#include "sdkfiles.h"
#endif

#define READ_INT(_b) (UINT32)(((UINT32)(((byte*)_b)[0]) << 24) | \
                     ((UINT32)(((byte*)_b)[1]) << 16) | \
                     ((UINT32)(((byte*)_b)[2]) << 8)  | \
                     ((UINT32)(((byte*)_b)[3])))

#define WRITE_INT(_b, _v) ((byte*)_b)[0] = \
                          (byte)((_v >> 24) & 0xFF); ((byte*)_b)[1] = \
                          (byte)((_v >> 16) & 0xFF); ((byte*)_b)[2] = \
                          (byte)((_v >> 8) & 0xFF); ((byte*)_b)[3] = \
                          (byte)(_v & 0xFF)

#define EMPTY_SLOT   ((UINT32)0xFFFFFFFF)

static UINT32 empty_block(SXMFraggedBuffer* buffer, UINT32 from) {

    unsigned int i;

    for (i = from; i < buffer->block_count; i++) {
        unsigned int b = i / 8;
        byte bit = i % 8;
        byte mask = (byte)(0x01 << bit);

        if (*((byte*)buffer + buffer->shift_to_empty_map + b) & mask) {
            return i;
        }
    }

    for (i = 0; i < from; i++) {
        unsigned int b = i / 8;
        byte bit = i % 8;
        byte mask = (byte)(0x01 << bit);

        if (*((byte*)buffer + buffer->shift_to_empty_map + b) & mask) {
            return i;
        }
    }

    return EMPTY_SLOT;
}

static void fill_block(SXMFraggedBuffer* buffer, unsigned int block) {

    unsigned int b = block / 8;
    byte bit = block % 8;
    byte mask = (byte)(0x01 << bit);
    mask = (byte)(~mask);
    *((byte*)buffer + buffer->shift_to_empty_map + b) &= mask;

    return;
}

static void erase_block(SXMFraggedBuffer* buffer, unsigned int block) {

    unsigned int b = block / 8;
    byte bit = block % 8;
    byte mask = (byte)(0x01 << bit);
    *((byte*)buffer + buffer->shift_to_empty_map + b) |= mask;

    return;
}

static BOOL is_filled_block(SXMFraggedBuffer* buffer, unsigned int block) {

    unsigned int b = block / 8;
    byte bit = block % 8;
    byte mask = (byte)(0x01 << bit);

    if (*((byte*)buffer + buffer->shift_to_empty_map + b) & mask) {
        return FALSE;
    }

    return TRUE;
}

SXMFraggedBuffer* sxm_fragged_buffer_init(byte *buffer,
                                          UINT32 buf_size,
                                          UINT32 block_size,
                                          FraggedBufferType type) {
    UINT32 i;
    SXMFraggedBuffer *fraggedBuffer = NULL;
    UINT32 block_count = 0;
    UINT32 map_size = 0;

    if (buffer == NULL){
        return NULL;
    }

    switch (type)
    {
        case OUT_BUFFER_INIT: {
            block_count = buf_size / block_size;
            map_size = (block_count + 7) / 8;
            fraggedBuffer = sxe_calloc(map_size + sizeof(SXMFraggedBuffer), sizeof(byte));
            if (fraggedBuffer == NULL) {
                return NULL;
            }
            fraggedBuffer->type = OUT_BUFFER_INIT;
            fraggedBuffer->shift_to_empty_map = sizeof(SXMFraggedBuffer);
            fraggedBuffer->buffer = buffer;
            break;
        }

        case IN_BUFFER_INIT: {
            byte* data = buffer;
            UINT32 data_size = buf_size;

            if (data_size < sizeof(SXMFraggedBuffer)) {
                return NULL;
            }

            fraggedBuffer = (SXMFraggedBuffer*)(void*)buffer;
            data += sizeof(SXMFraggedBuffer);
            data_size = (UINT32)(data_size - sizeof(SXMFraggedBuffer));
            map_size = data_size / (8 * block_size + 1);
            if (map_size * (8 * block_size + 1) < data_size) {
                map_size++;
            }

            block_count = (data_size - map_size) / block_size;
            fraggedBuffer->shift_to_empty_map = sizeof(SXMFraggedBuffer);
            data += map_size;
            data_size = (UINT32)(data_size - map_size);
            fraggedBuffer->type = IN_BUFFER_INIT;
            fraggedBuffer->buffer = data;
            break;
        }
    }

    if (fraggedBuffer != NULL) {

        fraggedBuffer->block_size = block_size;
        fraggedBuffer->map_size = map_size;
        fraggedBuffer->block_count = block_count;
        memset((byte*)fraggedBuffer + fraggedBuffer->shift_to_empty_map,
               0xFF, fraggedBuffer->map_size);

        memset(DATA_BUFFER_POINTER(fraggedBuffer), 0,
               fraggedBuffer->block_count * (fraggedBuffer->block_size));

        for (i = 0; i < fraggedBuffer->block_count; i++) {
            byte* dst = NEXT_BLOCK_POINT_BY_NUM(fraggedBuffer, i);
            WRITE_INT(dst, EMPTY_SLOT);
        }
        fraggedBuffer->empty_block_count = fraggedBuffer->block_count;
    }

    return fraggedBuffer;
}

void sxm_fragged_buffer_deinit(SXMFraggedBuffer *buffer) {

    if (buffer == NULL) {
        return;
    }

    switch (buffer->type)
    {
        case OUT_BUFFER_INIT: {
            buffer->buffer = NULL;
            sxe_free(buffer);
            break;
        }

        case IN_BUFFER_INIT: {
            buffer->block_count = 0;
            buffer->block_size = 0;
            buffer->buffer = NULL;
            break;
        }
    }

    return;
}

int sxm_fragged_buffer_load_out(SXMFraggedBuffer *buffer, byte *data_buffer) {

    if ((buffer == NULL) || (data_buffer == NULL)) {
        return SXM_FRAGG_INVAL;
    }

    if (buffer->type == IN_BUFFER_INIT) {
        return SXM_FRAGG_LOAD_INVAL;
    }

    buffer->buffer = data_buffer;

    return SXM_E_OK;
}

int sxm_fragged_buffer_load_in(SXMFraggedBuffer *buffer) {

    if (buffer == NULL) {
        return SXM_FRAGG_INVAL;
    }

    if (buffer->type == OUT_BUFFER_INIT) {
        return SXM_FRAGG_LOAD_INVAL;
    }

    buffer->buffer = ((byte*)buffer) + sizeof(SXMFraggedBuffer) + buffer->map_size;

    return SXM_E_OK;
}

static void fillStat(SXMFraggedBufferChangeStat *stat, unsigned int block) {

    if ((stat != NULL) &&
        (stat->block_change != NULL) &&
        (block < (unsigned int)(stat->size) * 8)) {

        unsigned int b = block / 8;
        byte bit = block % 8;
        byte mask = (byte)(0x01 << bit);
        stat->block_change[b] |= mask;
    }
}

static int internal_write_data(SXMFraggedBuffer * buffer,
                               unsigned int start_block,
                               byte *data, unsigned int size,
                               SXMFraggedBufferChangeStat *stat) {
    byte* data_iter = data;
    byte* dist;
    UINT32 need_size = size;
    unsigned int write_block = start_block;

    while (need_size > 0) {

        UINT32 write_size;

        dist = START_BLOCK(buffer, write_block);
        fillStat(stat, write_block);
        write_size = MIN(need_size, BLOCK_DATA_SIZE(buffer));
        memcpy(dist, data_iter, write_size);
        data_iter += write_size;
        need_size -= write_size;
        buffer->empty_block_count--;
        fill_block(buffer, write_block);
        write_block = (unsigned int)empty_block(buffer, write_block);
        if (need_size != 0) {
            WRITE_INT((NEXT_BLOCK_POINT(buffer, dist)), write_block);
        }
        else {
            WRITE_INT((NEXT_BLOCK_POINT(buffer, dist)), EMPTY_SLOT);
        }
    }

    return SXM_E_OK;
}

int sxm_fragged_buffer_write(SXMFraggedBuffer *buffer,
                             byte *data, UINT32 data_size,
                             SXMFraggedBufferChangeStat *stat) {
    UINT32 need_block;
    UINT32 first_block;

    if ((buffer == NULL) || (data == NULL)) {
        return SXM_FRAGG_INVAL;
    }

    need_block = (data_size + BLOCK_DATA_SIZE(buffer) - 1) / BLOCK_DATA_SIZE(buffer);
    if (need_block > buffer->empty_block_count) {
        return SXM_FRAGG_NO_MEM;
    }

    first_block = (UINT32)empty_block(buffer, 0);
    internal_write_data(buffer, first_block, data, data_size, stat);

    return (int)first_block;
}

int sxm_fragged_buffer_read(SXMFraggedBuffer *buffer,
                            UINT32 start_block,
                            UINT32 size,
                            byte* out) {
    UINT32 need_size = size;
    byte* read_iter = out;
    byte* src;

    if ((out == NULL) || (buffer == NULL)) {
        return SXM_FRAGG_INVAL;
    }

    if (start_block >= buffer->block_count) {
        return SXM_FRAGG_INVAL;
    }

    if (!is_filled_block(buffer, start_block)) {
        return SXM_FRAGG_NOT_DATA;
    }

    src = START_BLOCK(buffer, start_block);

    while (need_size > 0) {
        UINT32 read_size = MIN(need_size, BLOCK_DATA_SIZE(buffer));
        UINT32 next_block;

        memcpy(read_iter, src, read_size);
        read_iter += read_size;
        need_size -= read_size;
        next_block = READ_INT(NEXT_BLOCK_POINT(buffer, src));
        if (next_block == EMPTY_SLOT) {
            break;
        }

        src = START_BLOCK(buffer, (unsigned int)next_block);
    }

    return (int) (size - need_size);
}

int sxm_fragged_buffer_read_shift(SXMFraggedBuffer *buffer,
                                  UINT32 start_block,
                                  UINT32 byte_shift,
                                  UINT32 size, byte* out) {
    UINT32 need_size = size;
    UINT32 read_size;
    byte* read_iter = out;
    byte* src;
    unsigned int i;
    unsigned int block_skip;
    UINT32 next_block;

    if ((out == NULL) || (buffer == NULL)) {
        return SXM_FRAGG_INVAL;
    }

    if (start_block >= buffer->block_count) {
        return SXM_FRAGG_INVAL;
    }

    if (!is_filled_block(buffer, start_block)) {
        return SXM_FRAGG_NOT_DATA;
    }

    src = START_BLOCK(buffer, start_block);
    block_skip = byte_shift / BLOCK_DATA_SIZE(buffer);
    for (i = 0; i < block_skip; i++) {
        next_block = READ_INT(NEXT_BLOCK_POINT(buffer, src));
        if (next_block == EMPTY_SLOT) {
            return SXM_FRAGG_NOT_DATA;
        }
        src = START_BLOCK(buffer, (unsigned int)next_block);
    }

    byte_shift -= block_skip * BLOCK_DATA_SIZE(buffer);
    read_size = MIN(need_size, BLOCK_DATA_SIZE(buffer) - byte_shift);

    memcpy(read_iter, src + byte_shift, read_size);
    read_iter += read_size;
    need_size -= read_size;
    next_block = READ_INT(NEXT_BLOCK_POINT(buffer, src));
    if (next_block == EMPTY_SLOT || need_size == 0) {
        return (int)read_size;
    }

    read_size += (UINT32)sxm_fragged_buffer_read(buffer,
                                                 (UINT32)next_block,
                                                 need_size,
                                                 read_iter);
    return (int)read_size;
}

int sxm_fragged_buffer_remove(SXMFraggedBuffer *buffer,
                              UINT32 start_block,
                              SXMFraggedBufferChangeStat *stat) {
    byte* src;
    UINT32 next;
    UINT32 removed_block;

    if (buffer == NULL) {
        return SXM_FRAGG_INVAL;
    }

    if (start_block >= buffer->block_count) {
        return SXM_FRAGG_INVAL;
    }

    removed_block = start_block;
    next = 0;
    while (next != EMPTY_SLOT) {
        src = START_BLOCK(buffer, removed_block);
        next = READ_INT(NEXT_BLOCK_POINT(buffer, src));
        WRITE_INT(NEXT_BLOCK_POINT(buffer, src), EMPTY_SLOT);
        fillStat(stat, removed_block);
        erase_block(buffer, removed_block);
        buffer->empty_block_count++;
        if (next != EMPTY_SLOT) {
            removed_block = (UINT32)next;
        }
    }

    return SXM_E_OK;
}

int sxm_fragged_buffer_append(SXMFraggedBuffer *buffer,
                              UINT32 start_block,
                              UINT32 current_size,
                              byte* data,
                              UINT32 data_size,
                              SXMFraggedBufferChangeStat *stat) {
    UINT32 end_block = start_block;
    UINT32 need_block;
    UINT32 first_block;
    byte* src;
    byte* write_ptr = data;
    UINT32 next = 0;

    if (buffer == NULL) {
        return SXM_FRAGG_INVAL;
    }

    while (next != 0xFFFFFFFF) {
        src = START_BLOCK(buffer, end_block);
        next = READ_INT(NEXT_BLOCK_POINT(buffer, src));
        if (next == 0xFFFFFFFF) {
            break;
        }
        current_size -= BLOCK_DATA_SIZE(buffer);
        end_block =(UINT32) next;
    }

    need_block = (data_size - ((BLOCK_DATA_SIZE(buffer)) - current_size) + BLOCK_DATA_SIZE(buffer) - 1) / BLOCK_DATA_SIZE(buffer);
    if (need_block > buffer->empty_block_count) {
        return SXM_FRAGG_NO_MEM;
    }

    if (current_size != (BLOCK_DATA_SIZE(buffer))) {
        UINT32 write_size = MIN((BLOCK_DATA_SIZE(buffer)) - current_size, data_size);
        src = START_BLOCK(buffer, end_block);
        fillStat(stat, end_block);
        memcpy(src + current_size, write_ptr, write_size);
        data_size -= write_size;
        write_ptr += write_size;
    }

    if (data_size > 0) {
        first_block = (UINT32)empty_block(buffer, end_block);
        WRITE_INT(NEXT_BLOCK_POINT_BY_NUM(buffer, end_block), first_block);
        internal_write_data(buffer, first_block, write_ptr, data_size, stat);
    }

    return SXM_E_OK;
}

int sxm_fragged_buffer_replace(SXMFraggedBuffer *buffer,
                               UINT32 start_block,
                               UINT32 byte_shift,
                               byte *data,
                               UINT32 data_size,
                               SXMFraggedBufferChangeStat *stat) {
    UINT32 need_size = data_size;
    UINT32 write_size;
    byte* write_iter = data;
    byte* dst;
    unsigned int i;
    unsigned int block_skip;
    UINT32 next_block;

    if ((buffer == NULL) || (data == NULL)) {
        return SXM_FRAGG_INVAL;
    }

    if (start_block >= buffer->block_count) {
        return SXM_FRAGG_INVAL;
    }

    dst = START_BLOCK(buffer, start_block);
    block_skip = byte_shift / BLOCK_DATA_SIZE(buffer);
    for (i = 0; i < block_skip; i++) {
        next_block = READ_INT(NEXT_BLOCK_POINT(buffer, dst));
        if (next_block == EMPTY_SLOT) {
            return SXM_FRAGG_NOT_DATA;
        }
        dst = START_BLOCK(buffer, (unsigned int)next_block);
    }

    byte_shift -= block_skip * BLOCK_DATA_SIZE(buffer);
    write_size = MIN(need_size, BLOCK_DATA_SIZE(buffer) - byte_shift);
    fillStat(stat, BLOCK_NUM(buffer, dst));
    memcpy(dst + byte_shift, write_iter, write_size);
    write_iter += write_size;
    need_size -= write_size;
    if (need_size == 0) {
        return SXM_E_OK;
    }

    next_block = READ_INT(NEXT_BLOCK_POINT(buffer, dst));
    while (need_size > 0) {
        if (next_block == EMPTY_SLOT) {
            next_block = empty_block(buffer, BLOCK_NUM(buffer, dst));
            if (next_block == EMPTY_SLOT) {
                return SXM_FRAGG_NO_MEM;
            }
            fill_block(buffer, (unsigned int)next_block);
            buffer->empty_block_count--;
            WRITE_INT(NEXT_BLOCK_POINT(buffer, dst), next_block);
        }
        dst = START_BLOCK(buffer, (UINT32)next_block);
        write_size = MIN(need_size, BLOCK_DATA_SIZE(buffer));
        fillStat(stat, next_block);
        memcpy(dst, write_iter, write_size);
        write_iter += write_size;
        need_size -= write_size;
    }

    return SXM_E_OK;
}

int sxm_fragged_buffer_allocate(SXMFraggedBuffer *buffer,
                                UINT32 alloc_size,
                                byte init_byte,
                                SXMFraggedBufferChangeStat *stat) {
    byte* dist;
    UINT32 need_size = alloc_size;
    UINT32 write_block;
    unsigned int need_block;
    UINT32 first_block;

    if (buffer == NULL) {
        return SXM_FRAGG_INVAL;
    }

    need_block = (alloc_size + BLOCK_DATA_SIZE(buffer) - 1) / BLOCK_DATA_SIZE(buffer);

    if (need_block > buffer->empty_block_count) {
        return SXM_FRAGG_NO_MEM;
    }

    first_block = (UINT32)empty_block(buffer, 0U);
    write_block = first_block;

    do {
        UINT32 write_size;

        dist = START_BLOCK(buffer, write_block);
        write_size = MIN(need_size, BLOCK_DATA_SIZE(buffer));
        fillStat(stat, write_block);
        memset(dist, init_byte, write_size);
        need_size -= write_size;
        buffer->empty_block_count--;
        fill_block(buffer, write_block);
        write_block = (UINT32)empty_block(buffer, write_block);

        if (need_size != 0) {
            WRITE_INT(NEXT_BLOCK_POINT(buffer, dist), (int)write_block);
        }
        else {
            WRITE_INT(NEXT_BLOCK_POINT(buffer, dist), EMPTY_SLOT);
        }

    } while (need_size > 0);

    return (int)first_block;
}

int sxm_fragged_buffer_copy(SXMFraggedBuffer *from,
                            SXMFraggedBuffer *to,
                            UINT32 start_block,
                            UINT32 size,
                            SXMFraggedBufferChangeStat *stat) {
    UINT32 need_block;
    UINT32 first_block;
    UINT32 need_size = size;
    UINT32 curr_size;
    byte* src;

    if ((from == NULL) || (to == NULL)) {
        return SXM_FRAGG_INVAL;
    }

    need_block = (size + BLOCK_DATA_SIZE(to) - 1) / BLOCK_DATA_SIZE(to);
    if (need_block > to->empty_block_count) {
        return SXM_FRAGG_NO_MEM;
    }

    if (start_block >= from->block_count) {
        return SXM_FRAGG_INVAL;
    }

    first_block = (UINT32)sxm_fragged_buffer_allocate(to, 0U, 0U, stat);
    curr_size = 0;
    src = START_BLOCK(from, start_block);

    while (need_size > 0) {
        UINT32 read_size = MIN(need_size, BLOCK_DATA_SIZE(from));
        UINT32 next_block;
        int rc = sxm_fragged_buffer_append(to, first_block, curr_size, src, read_size, stat);

        if (rc != SXM_E_OK) {
            return rc;
        }

        curr_size += read_size;
        need_size -= read_size;
        next_block = READ_INT(NEXT_BLOCK_POINT(from, src));

        if (next_block == EMPTY_SLOT) {
            break;
        }

            src = START_BLOCK(from, (UINT32)next_block);
    }

    return (int)first_block;
}
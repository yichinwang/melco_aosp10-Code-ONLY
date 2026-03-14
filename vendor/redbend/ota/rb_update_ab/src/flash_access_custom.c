#include <stdlib.h>
#include <sys/types.h>
#include <sys/stat.h>
#include <fcntl.h>
#include <errno.h>
#include <string.h>
#include <stdio.h>
#include "flash_access_api.h"
#include "flash_access_custom.h"
#include <unistd.h>
#ifdef __linux__
#include <linux/fs.h>
#include <sys/ioctl.h>
#endif

#ifdef __INTEGRITY
#define lseek64 lseek
#endif

#define LOG_PREFIX "RB custom_FA: "
#define CUSTOM_ERROR(args...) UA_LOG(LOG_LEVEL_VERBOSE, args)
#define CUSTOM_TRACE(args...) UA_LOG(LOG_LEVEL_DEBUG, args)

#include "ua_log_api.h"

#define CUSTOM_BLOCK_SIZE 0x10000 // Not Same as mtd device to allow deltas with smaller sector size

typedef struct
{
    int fd;
    unsigned long long size;
} custom_ctx_t;

static unsigned int custom_get_block_size(fa_part_ctx_t *fa_ctx)
{
    (void)fa_ctx; // Suppress -Wunused-parameter
    return CUSTOM_BLOCK_SIZE;
}

static long custom_read(fa_part_ctx_t *fa_ctx, char *data, unsigned long long offset, unsigned long len)
{
    ssize_t ret_size;
    custom_ctx_t *ctx = (custom_ctx_t *)fa_ctx->priv_ctx;

    // seek beyond the end of device is not allowed in read
    if (offset >= ctx->size)
    {
        CUSTOM_TRACE("custom_read: seek 0x%llx is beyond the end of device %llx\n", offset, ctx->size);
        return 0;
    }

    if (lseek64(ctx->fd, offset, SEEK_SET) < 0)
    {
        CUSTOM_ERROR("Error seek to address 0x%llx, %s\n", offset, strerror(errno));
        return -1;
    }

    // device size allows to read and not everything was read
    // len cannot be larger than SSIZE_MAX
    if ((ret_size = read(ctx->fd, data, len)) < (ssize_t)len && ctx->size >= offset + len)
    {
        CUSTOM_ERROR("Read error at address 0x%llx, %s\n", offset, strerror(errno));
        return -1;
    }

    if (ret_size < (ssize_t)len)
    {
        CUSTOM_TRACE("short read of 0x%zx out of 0x%lx, offset 0x%llx,"
                     "handle %d, device size 0x%llx\n",
                     ret_size, len, offset, ctx->fd, ctx->size);
    }

    UA_LOG(LOG_LEVEL_DEBUG2, "read 0x%lx@0x%llx\n", len, offset);

    return 0;
}

static long custom_write(fa_part_ctx_t *fa_ctx, char *data, unsigned long long offset, unsigned long size)
{
    long long ret_size;
    custom_ctx_t *ctx = (custom_ctx_t *)fa_ctx->priv_ctx;

    // seek beyond the end of device is not allowed in write
    if (offset >= ctx->size)
    {
        CUSTOM_TRACE("custom_write: seek 0x%llx is beyond the end of device %llx\n", offset, ctx->size);
        return 0;
    }

    if (lseek64(ctx->fd, offset, SEEK_SET) < 0)
    {
        CUSTOM_ERROR("Error seek to address 0x%llx, %s\n", offset, strerror(errno));
        return -1;
    }

    if ((ret_size = write(ctx->fd, data, size)) < (long long)size)
    {
        // either real write failure or
        // device is big enough to write all and not all written
        if (ret_size < 0 || ctx->size >= offset + size)
        {
            CUSTOM_ERROR("Write error at address 0x%llx, 0x%lx, %s, "
                         "handle %d, device size 0x%llx\n",
                         offset, size, strerror(errno), ctx->fd, ctx->size);

            return -1;
        }

        CUSTOM_TRACE("write size returned 0x%llx, size requested 0x%lx, device size 0x%llx, handle %d\n", ret_size, size, ctx->size,
                     ctx->fd);
    }

    CUSTOM_TRACE("block address 0x%llx written\n", offset);
    return 0;
}

static long custom_sync(fa_part_ctx_t *fa_ctx)
{
    custom_ctx_t *ctx = (custom_ctx_t *)fa_ctx->priv_ctx;
    if (fdatasync(ctx->fd) < 0)
    {
        if (errno == EINVAL || errno == EROFS)
            sync();
        else
        {
            CUSTOM_ERROR("fsync error for %d, %s\n", ctx->fd, strerror(errno));
            return -1;
        }
    }
    return 0;
}

static long custom_write_block(fa_part_ctx_t *fa_ctx, char *data, unsigned long long offset)
{
    long ret = 0;

    ret = custom_write(fa_ctx, data, offset, CUSTOM_BLOCK_SIZE);
    if (!ret)
        ret = custom_sync(fa_ctx);

    return ret;
}

static long custom_partition_close(fa_part_ctx_t *fa_ctx)
{
    custom_ctx_t *ctx = (custom_ctx_t *)fa_ctx->priv_ctx;

    if (ctx->fd < 0)
        goto End;

    close(ctx->fd);
    ctx->fd = -1;
End:
    return 0;
}

static long custom_partition_open(fa_part_ctx_t *fa_ctx, const char *device_name, fa_open_mode_t open_mode)
{
    custom_ctx_t *ctx = (custom_ctx_t *)fa_ctx->priv_ctx;
    int res = -1;
    struct stat st;

    ctx->fd = open(device_name, open_mode == OMODE_READ_ONLY ? O_RDONLY : O_RDWR);
    if (ctx->fd < 0)
    {
        CUSTOM_ERROR("Error opening %s, %s\n", device_name, strerror(errno));
        goto End;
    }

    if (stat(device_name, &st))
    {
        CUSTOM_ERROR("Error on stat %s, %s\n", device_name, strerror(errno));
        goto End;
    }

    ctx->size = st.st_size;

    if (S_ISBLK(st.st_mode))
    {
#ifdef __linux__
        if (ioctl(ctx->fd, BLKGETSIZE64, &ctx->size) < 0)
        {
            CUSTOM_ERROR("Unable to determine device[block] size for %s. %s\n", device_name, strerror(errno));
            goto End;
        }
#endif
#ifdef __QNX__
        ctx->size = (unsigned long long)st.st_blocksize * st.st_nblocks;
#endif
#ifdef __INTEGRITY
        ctx->size = (unsigned long long)st.st_blksize * st.st_blocks;
#endif
    }
    else if (!ctx->size)
    {
        CUSTOM_ERROR("Unable to determine device[file] size for %s.\n", device_name);
        goto End;
    }

    CUSTOM_TRACE("Opened device %s, handle %d, read-only %d, size 0x%lx\n", device_name, ctx->fd, open_mode == OMODE_READ_ONLY,
                 (unsigned long)ctx->size);

    res = 0;
End:
    return res;
}

static void custom_uninit(fa_part_ctx_t *fa_ctx) { free(fa_ctx->priv_ctx); }

static fa_caps_t custom_get_caps()
{
    fa_caps_t caps = {
        .has_finalize = 0,
        .has_fast_resume = 0,
    };

    return caps;
}

static fa_cbs_t custom_cbs = {
    .uninit = custom_uninit,
    .open = custom_partition_open,
    .close = custom_partition_close,
    .read = custom_read,
    .write = custom_write,
    .write_block = custom_write_block,
    .get_block_size = custom_get_block_size,
    .sync = custom_sync,
    .finalize = NULL,
    .handle_exclude_range = NULL,
    .get_capabilities = custom_get_caps,
};

long custom_init(fa_part_ctx_t *fa_ctx)
{
    custom_ctx_t *custom_ctx;

    custom_ctx = (custom_ctx_t *)calloc(1, sizeof(custom_ctx_t));
    if (!custom_ctx)
        return -ENOMEM;
    custom_ctx->fd = -1;
    custom_ctx->size = 0;

    fa_ctx->priv_ctx = (void *)custom_ctx;
    fa_ctx->cbs = &custom_cbs;
    return 0;
}

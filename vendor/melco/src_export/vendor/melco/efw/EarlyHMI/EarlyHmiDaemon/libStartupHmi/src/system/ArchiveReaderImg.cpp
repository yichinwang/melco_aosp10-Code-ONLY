/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ArchiveReaderImg.h"

#include "OperationOverflow.h"

#include <fcntl.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

namespace {
const uint16_t BLOCK_SIZE = 512;
constexpr size_t SIZE_HEADER = BLOCK_SIZE * sizeof(uint8_t);
/*!
 * @brief standard header of the files compressed with deflate
 */
struct DeflateDataHeader {
    unsigned char magic[8]; /* "SPLASH!!" */
    uint32_t display_id;
    uint32_t width;
    uint32_t height;
    uint32_t fps;
    uint32_t num_frames;
    uint32_t type;
    uint32_t blocks;
    uint32_t img_size;
    uint32_t offset;
    uint8_t reserved[];
};
}  // namespace

uint8_t* ArchiveReaderImg::readFile(const std::string& filename)
{
    uint8_t* data = nullptr;
    uint8_t headerBuffer[SIZE_HEADER];
    DeflateDataHeader* pHeader = (DeflateDataHeader*)headerBuffer;
    static_assert(sizeof(DeflateDataHeader) < SIZE_HEADER, "DeflateDataHeader buffer is too small");

    int fd = open(filename.c_str(), O_RDONLY);
    if (fd == -1) {
        return data;
    }

    if (read(fd, (void*)pHeader, SIZE_HEADER) != SIZE_HEADER) {
        close(fd);
        return data;
    }
    size_t read_size = 0;
    overflow::isMul((size_t)pHeader->blocks, (size_t)BLOCK_SIZE, read_size);

    // Create buffer
    data = (uint8_t*)malloc(read_size);
    if (data == nullptr) {  // LCOV_EXCL_BR_LINE
        close(fd);
        return data;
    }

    if (read(fd, data, read_size) != (ssize_t)read_size) {
        close(fd);
        return data;
    }

    mWidth = pHeader->width;
    mHeight = pHeader->height;
    mFps = pHeader->fps;
    mNum_frames = pHeader->num_frames;

    close(fd);

    return data;
}

uint32_t ArchiveReaderImg::getWidth() const { return mWidth; }

uint32_t ArchiveReaderImg::getHeight() const { return mHeight; }

uint32_t ArchiveReaderImg::getFps() const { return mFps; }

uint32_t ArchiveReaderImg::getNumFrames() const { return mNum_frames; }

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

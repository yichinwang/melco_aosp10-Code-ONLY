/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AssetFileCreator.h"
#include <fstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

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

DeflateDataHeader initDataStruct()
{
    DeflateDataHeader dataStruct;
    unsigned char buf[] = {'S', 'P', 'L', 'A', 'S', 'H', '!', '!'};
    for (int i = 0; i < 8; i++) {
        dataStruct.magic[i] = buf[i];
    }
    dataStruct.display_id = 0;
    dataStruct.width = 1280;
    dataStruct.height = 768;
    dataStruct.fps = 1;
    dataStruct.num_frames = 30;
    dataStruct.type = 1;
    dataStruct.blocks = 1;
    dataStruct.img_size = 1;
    dataStruct.offset = 1;
    return dataStruct;
}

AssetFileCreator::AssetFileCreator(std::string assetRoot)
    : m_AssetRoot(assetRoot)
{
}

AssetFileCreator::~AssetFileCreator() { system(("rm -rf " + m_AssetRoot).c_str()); }

std::string AssetFileCreator::createFile(std::string path, std::string fileName)
{
    std::string dirPath;
    if (path.empty()) {
        dirPath = m_AssetRoot;
    }
    else {
        dirPath = m_AssetRoot + "/" + path;
    }
    std::string filePath = dirPath + "/" + fileName;
    system(("mkdir -p " + dirPath).c_str());
    system(("touch " + filePath).c_str());
    return filePath;
}

std::string AssetFileCreator::createAnimationFile(std::string fileName)
{
    DeflateDataHeader dataStruct = initDataStruct();

    return createAnimationFile(&dataStruct, fileName);
}

std::string AssetFileCreator::createAnimationFile(DeflateDataHeader* data, std::string fileName)
{
    char buf[1024] = "";
    return createAnimationFile(data, buf, 1024, fileName);
}

std::string AssetFileCreator::createAnimationFile(DeflateDataHeader* data,
                                                  char* buf,
                                                  int size,
                                                  std::string fileName)
{
    if (data) {
        FILE* pfile = fopen(fileName.c_str(), "w+b");
        fwrite(data, sizeof(DeflateDataHeader), 1, pfile);
        fwrite(buf, 1, size, pfile);
        /*
         * Although the documentation for fclose states, that it automatically flushes userspace
         * buffers, in case of success, it's not true for glibc 2.27 under Ubuntu. It might be a
         * bug in the standard library. This is the reason why fflush is used explicitly here.
         */
        fflush(pfile);
        fclose(pfile);
    }
    return fileName;
}

std::string AssetFileCreator::createEmptyAnimationFile(std::string fileName)
{
    DeflateDataHeader dataStruct = initDataStruct();
    const size_t block_size = 512;
    const size_t size = block_size - sizeof(DeflateDataHeader) + 4;
    char buf[size] = "";

    for (int i = 0; i < 4; i++) {
        buf[size - 4 + i] = "test"[i];
    }

    FILE* pfile = fopen(fileName.c_str(), "w+b");
    fwrite(&dataStruct, sizeof(DeflateDataHeader), 1, pfile);
    fwrite(buf, 1, size, pfile);

    fflush(pfile);
    fclose(pfile);

    return fileName;
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

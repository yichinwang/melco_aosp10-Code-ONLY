/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ZipWriter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

ZipWriter::ZipWriter()
    // Can't create ::ZipWriter without a stream, so temporarily use stdout
    : m_writer(stdout)
{
}

bool ZipWriter::open(const std::string& filePath)
{
    bool success = false;
    m_file.reset(fopen(filePath.c_str(), "w+b"));
    if (m_file) {
        m_writer = ::ZipWriter(m_file.get());
        success = true;
    }
    return success;
}

bool ZipWriter::write(const std::string& fileName, const std::string& fileContent)
{
    bool success = false;
    int32_t result = m_writer.StartEntry(fileName.c_str(), ::ZipWriter::kCompress);
    if (result == 0) {
        result = m_writer.WriteBytes(fileContent.c_str(), fileContent.size());
        if (result == 0) {
            success = true;
        }

        result = m_writer.FinishEntry();
        if (result != 0) {
            success = false;
        }
    }
    return success;
}

bool ZipWriter::close()
{
    bool success = false;
    int32_t result = m_writer.Finish();
    if (result == 0) {
        m_file.reset();
        success = true;
    }
    return success;
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

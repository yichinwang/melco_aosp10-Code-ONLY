#include "SystemContext.h"
#include <ArchiveReaderImg.h>
#include <FileSystemProvider.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

SystemContext& SystemContext::getInstance()
{
    static SystemContext instance;  // LCOV_EXCL_LINE
    return instance;
}

SystemContext::SystemContext()
{
    setFileSystemProvider(nullptr);
    setArchiveReader(nullptr);
}

void SystemContext::setFileSystemProvider(IFileSystemProvider* fileSystemProvider)
{
    // FIXME After fixing all fs-related tests this should be removed
    if (fileSystemProvider == nullptr)
        fileSystemProvider = new FileSystemProvider();

    m_fileSystemProvider = std::unique_ptr<IFileSystemProvider>(fileSystemProvider);
}

void SystemContext::setArchiveReader(IArchiveReaderImg* archiveReader)
{
    // FIXME After fixing all fs-related tests this should be removed
    if (archiveReader == nullptr)
        archiveReader = new ArchiveReaderImg();

    m_archiveReader = std::unique_ptr<IArchiveReaderImg>(archiveReader);
}

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP

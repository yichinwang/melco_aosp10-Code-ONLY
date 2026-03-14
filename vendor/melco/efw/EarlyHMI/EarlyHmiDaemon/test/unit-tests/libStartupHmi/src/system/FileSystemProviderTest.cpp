/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileSystemProvider.h"
#include "gmock/gmock.h"
#include <cstdlib>
#include <fstream>
#include <sys/inotify.h>

using com::mitsubishielectric::ahu::earlyhmi::lib::FileSystemProvider;
using com::mitsubishielectric::ahu::earlyhmi::lib::IFileSystemProvider;
using testing::Contains;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

static const std::string TEST_DIR = "/tmp/ehmitest";
static const std::string TEST_FILE = "/tmp/ehmitest.txt";
static const std::string TEST_STRING = "TestString";

class FileSystemProviderTest : public ::testing::Test {
protected:
    std::unique_ptr<IFileSystemProvider> mFileSystem = std::make_unique<FileSystemProvider>();
};

TEST_F(FileSystemProviderTest, fileSystemProviderListEmptyDir)
{
    system(("rm -rf " + TEST_DIR).c_str());
    system(("mkdir -p " + TEST_DIR).c_str());

    std::vector<std::string> fileList;

    bool result = mFileSystem->getFileList(TEST_DIR, fileList, lib::FileType::ANY);

    system(("rm -rf " + TEST_DIR).c_str());

    ASSERT_TRUE(result);
    ASSERT_THAT(fileList, Contains("."));
    ASSERT_THAT(fileList, Contains(".."));
}

TEST_F(FileSystemProviderTest, fileSystemProviderListNonEmptyDir)
{
    system(("rm -rf " + TEST_DIR).c_str());
    system(("mkdir -p " + TEST_DIR).c_str());
    system(("touch " + TEST_DIR + "/test1").c_str());

    std::vector<std::string> fileList;

    bool result = mFileSystem->getFileList(TEST_DIR, fileList, lib::FileType::ANY);

    system(("rm -rf " + TEST_DIR).c_str());

    ASSERT_TRUE(result);
    ASSERT_THAT(fileList, Contains("."));
    ASSERT_THAT(fileList, Contains(".."));
    ASSERT_THAT(fileList, Contains("test1"));
}

TEST_F(FileSystemProviderTest, fileSystemProviderListNonEmptyDirRegular)
{
    system(("rm -rf " + TEST_DIR).c_str());
    system(("mkdir -p " + TEST_DIR).c_str());
    system(("touch " + TEST_DIR + "/test1").c_str());

    std::vector<std::string> fileList;

    bool result = mFileSystem->getFileList(TEST_DIR, fileList, lib::FileType::REG);

    system(("rm -rf " + TEST_DIR).c_str());

    ASSERT_TRUE(result);
    ASSERT_THAT(fileList, Contains("test1"));
}

TEST_F(FileSystemProviderTest, fileSystemProviderListDirError)
{
    system(("rm -rf " + TEST_DIR).c_str());

    std::vector<std::string> fileList;

    bool result = mFileSystem->getFileList(TEST_DIR, fileList, lib::FileType::ANY);

    ASSERT_FALSE(result);
    ASSERT_TRUE(fileList.empty());
}

TEST_F(FileSystemProviderTest, fileSystemProviderGetFileTypeOK)
{
    system(("touch " + TEST_FILE).c_str());

    lib::FileType result = mFileSystem->getFileType(TEST_FILE);

    system(("rm -f " + TEST_FILE).c_str());
    ASSERT_EQ(result, lib::FileType::REG);
}

TEST_F(FileSystemProviderTest, fileSystemProviderGetFileTypeError)
{
    lib::FileType result = mFileSystem->getFileType(TEST_FILE);

    ASSERT_EQ(result, lib::FileType::NONE);
}

TEST_F(FileSystemProviderTest, fileSystemProviderFileReadableNotExist)
{
    bool result = mFileSystem->isFileReadable(TEST_FILE);

    ASSERT_FALSE(result);
}

TEST_F(FileSystemProviderTest, fileSystemProviderFileReadableNoAccess)
{
    system(("touch " + TEST_FILE).c_str());
    system(("chmod 000 " + TEST_FILE).c_str());

    bool result = mFileSystem->isFileReadable(TEST_FILE);

    system(("rm -f " + TEST_FILE).c_str());
    ASSERT_FALSE(result);
}

TEST_F(FileSystemProviderTest, fileSystemProviderFileReadableTrue)
{
    system(("touch " + TEST_FILE).c_str());

    bool result = mFileSystem->isFileReadable(TEST_FILE);

    system(("rm -f " + TEST_FILE).c_str());
    ASSERT_TRUE(result);
}

TEST_F(FileSystemProviderTest, fileSystemProviderFileReadStringNotExist)
{
    std::string str;

    bool result = mFileSystem->readString(TEST_FILE, str);

    ASSERT_FALSE(result);
    ASSERT_TRUE(str.empty());
}

TEST_F(FileSystemProviderTest, fileSystemProviderFileReadStringZeroLength)
{
    system(("touch " + TEST_FILE).c_str());
    std::string str;

    bool result = mFileSystem->readString(TEST_FILE, str);

    system(("rm -f " + TEST_FILE).c_str());
    ASSERT_TRUE(result);
    ASSERT_TRUE(str.empty());
}

TEST_F(FileSystemProviderTest, fileSystemProviderFileReadStringOK)
{
    system(("echo -n " + TEST_STRING + " > " + TEST_FILE).c_str());
    std::string str;

    bool result = mFileSystem->readString(TEST_FILE, str);

    system(("rm -f " + TEST_FILE).c_str());
    ASSERT_TRUE(result);
    ASSERT_EQ(str, TEST_STRING);
}

TEST_F(FileSystemProviderTest, fileSystemProviderDeleteError)
{
    bool result = mFileSystem->deleteFile(TEST_FILE);

    ASSERT_FALSE(result);
}

TEST_F(FileSystemProviderTest, fileSystemProviderDeleteOK)
{
    system(("touch " + TEST_FILE).c_str());

    bool result = mFileSystem->deleteFile(TEST_FILE);

    ASSERT_TRUE(result);
}

TEST_F(FileSystemProviderTest, fileSystemProviderOpenFileDescriptorAsRead)
{
    system(("touch " + TEST_FILE).c_str());

    int fd = mFileSystem->open(TEST_FILE, IFileSystemProvider::FSPFlags::Read);
    mFileSystem->close(fd);

    system(("rm -f " + TEST_FILE).c_str());
    ASSERT_TRUE(fd >= 0);
}

TEST_F(FileSystemProviderTest, fileSystemProviderOpenFileDescriptorAsWrite)
{
    system(("touch " + TEST_FILE).c_str());

    int fd = mFileSystem->open(TEST_FILE, IFileSystemProvider::FSPFlags::Write);
    mFileSystem->close(fd);

    system(("rm -f " + TEST_FILE).c_str());
    ASSERT_TRUE(fd >= 0);
}

TEST_F(FileSystemProviderTest, fileSystemProviderOpenFileDescriptorAsNone)
{
    int fd = mFileSystem->open(TEST_FILE, IFileSystemProvider::FSPFlags::None);
    ASSERT_TRUE(fd == -1);
}

TEST_F(FileSystemProviderTest, fileSystemProviderOpenInotify)
{
    int fd = mFileSystem->inotify_init();
    bool result = mFileSystem->inotify_add_watch(fd, "/tmp", IN_CREATE);
    mFileSystem->close(fd);

    ASSERT_TRUE(result);
}

TEST_F(FileSystemProviderTest, fileSystemPoll)
{
    pollfd pfd = {.fd = mFileSystem->open("/dev/zero", IFileSystemProvider::FSPFlags::Read),
                  .events = POLLIN,
                  .revents = 0};

    int result = mFileSystem->poll(&pfd, 1, 100);
    mFileSystem->close(pfd.fd);

    ASSERT_EQ(pfd.revents, POLLIN);
    ASSERT_EQ(result, 1);
}

TEST_F(FileSystemProviderTest, fileSystemFdRead)
{
    system(("echo -n '" + TEST_STRING + "' > " + TEST_FILE).c_str());
    char buffer[16] = {};

    int fd = mFileSystem->open(TEST_FILE, IFileSystemProvider::FSPFlags::Read);
    ssize_t readlen = mFileSystem->read(fd, buffer, sizeof(buffer));

    system(("rm -f " + TEST_FILE).c_str());

    ASSERT_EQ((ssize_t)TEST_STRING.size(), readlen);
    buffer[readlen] = 0;
    ASSERT_EQ(TEST_STRING, std::string(buffer));
}

TEST_F(FileSystemProviderTest, fileSystemFdWrite)
{
    system(("touch " + TEST_FILE).c_str());

    int fd = mFileSystem->open(TEST_FILE, IFileSystemProvider::FSPFlags::ReadWrite);
    ssize_t writelen = mFileSystem->write(fd, TEST_STRING.c_str(), TEST_STRING.size());

    ASSERT_EQ((ssize_t)TEST_STRING.size(), writelen);
    std::fstream fStream(TEST_FILE);
    std::string str;
    fStream >> str;
    ASSERT_EQ(TEST_STRING, str);

    system(("rm -f " + TEST_FILE).c_str());
}
}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MeDevInfoConfig.h"
#include "MeDevInfoDevice.h"
#include "gtest_files.h"

#include <gtest/gtest.h>
#include <limits>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

enum OverGetBlockSize : uint32_t
{
    OverGetBlockSize_None = std::numeric_limits<uint32_t>::max(),
    OverGetBlockSize_0 = 0,
    OverGetBlockSize_1 = 1,
    OverGetBlockSize_256 = 256,
    OverGetBlockSize_512 = 512,
    OverGetBlockSize_4096 = 4096,
};

enum OverImageSize : uint32_t
{
    OverGetImageSize_None = std::numeric_limits<uint32_t>::max(),
    OverGetImageSize_1 = 1,
    OverGetImageSize_4_512 = 4 * OverGetBlockSize_512,
};

enum OverOpenDstFile : uint32_t
{
    OverOpenDstFile_None = std::numeric_limits<uint32_t>::max(),
    OverOpenDstFile_As_a = 1,
};

enum OverImageOffset : uint32_t
{
    OverGetImageOffset_None = std::numeric_limits<uint32_t>::max() - 1,
    OverGetImageOffset_Invalid = std::numeric_limits<uint32_t>::max(),
};

enum OverFilePath : uint32_t
{
    OverFilePath_None = std::numeric_limits<uint32_t>::max(),
    OverFilePath_Invalid = 1,
    OverFilePath_Empty = 2,
    OverFilePath_EmptyContent = 3,
};

// Initial state of block-device me-devinfo as a reference to compare
const char* getMeDevInfoPathRef()
{
    return "vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo/ref/blkdev.stub.4_512";
}

// Result of storing source of size 512 to the last
//  partition of size 512 of block-device me-devinfo as a reference to compare
const char* getMeDevInfoPathRef_b512_s512_pLast()
{
    return "vendor/melco/nativeservice/DiagDaemon/test/res/"
        "medevinfo/ref/blkdev.stub.4_512.b512_s512_pLast";
}

// Result of storing source of size 4096 to the first
//  partition of size 512 of block-device me-devinfo as a reference to compare
const char* getMeDevInfoPathRef_b512_s4096_p1()
{
    return "vendor/melco/nativeservice/DiagDaemon/test/res/"
        "medevinfo/ref/blkdev.stub.4_512.b512_s4096_p1";
}

// Result of storing source of size 512 to the first
//  partition of size 4096 of block-device me-devinfo as a reference to compare
const char* getMeDevInfoPathRef_b4096_s512_p1()
{
    return "vendor/melco/nativeservice/DiagDaemon/test/res/"
        "medevinfo/ref/blkdev.stub.4_512.b4096_s512_p1";
}

// Result of storing source of size 256 to the second
//  partition of size 512 of block-device me-devinfo as a reference to compare
const char* getMeDevInfoPathRef_b512_s256_p2()
{
    return "vendor/melco/nativeservice/DiagDaemon/test/res/"
        "medevinfo/ref/blkdev.stub.4_512.b512_s256_p2";
}

// Result of storing source of size 512 to the last and source of size 256 to the 2nd
//  partition of size 512 of block-device me-devinfo as a reference to compare
const char* getMeDevInfoPathRef_b512_s512_pLast__s256_p2()
{
    return "vendor/melco/nativeservice/DiagDaemon/test/res/"
        "medevinfo/ref/blkdev.stub.4_512.b512_s512_pLast__s256_p2";
}

// Initial state of backup tmp file as a reference to compare
const char* getBackupTmpPathRef()
{
    return "vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo/ref/blkdev.backuptmp.stub";
}

class MeDevInfoDeviceTest_Base : public ::testing::Test, public MeDevInfoDevice
{
public:
    MeDevInfoDeviceTest_Base()
    {
        initialize(std::shared_ptr<IMeDevInfoConfig>(new MeDevInfoConfig()));
    }
};

class MeDevInfoConfigMock : public MeDevInfoConfig
{
public:
    MeDevInfoConfigMock() :
        mOverImageOffset(OverGetImageOffset_None),
        mOverFilePath(OverFilePath_None)
    {}

    virtual const char* getMeDevInfoPath()
    {
        return "vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo/blkdev.stub.4_512";
    }

    virtual const char* getBackupTmpPath()
    {
        switch(mOverFilePath) {
            case OverFilePath_Empty:
            case OverFilePath_EmptyContent:
                return "";
            case OverFilePath_Invalid:
                return "some/invalid/path";
            case OverFilePath_None:
            default:
                return "vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo/blkdev.backuptmp.stub";
        }
    }

    virtual uint32_t getImageOffset()
    {
        switch (mOverImageOffset) {
            case OverGetImageOffset_Invalid:
                return mOverImageOffset;
            case OverGetImageOffset_None:
            default:
                return MeDevInfoConfig::getImageOffset();
        }
    }

    void setUp(OverImageOffset overImageOffset)
    {
        mOverImageOffset = overImageOffset;
    }

    void setUp(OverFilePath overFilePath)
    {
        mOverFilePath = overFilePath;
    }

    void tearDown()
    {
        mOverImageOffset = OverGetImageOffset_None;
        mOverFilePath = OverFilePath_None;
    }

private:
    OverImageOffset mOverImageOffset;
    OverFilePath mOverFilePath;
};

class MeDevInfoDeviceTest_BaseBlkDev : public ::testing::Test, public MeDevInfoDevice
{
public:
    MeDevInfoDeviceTest_BaseBlkDev() :
        mMeDevInfoConfig(new MeDevInfoConfigMock()),
        mOverGetBlockSize(OverGetBlockSize_None),
        mOverImageSize(OverGetImageSize_None),
        mOverOpenDstFile(OverOpenDstFile_None)
    {
        MeDevInfoDevice::initialize(mMeDevInfoConfig);
    }

    void setUpFunc(OverGetBlockSize overGetBlockSize,
                    OverImageSize overImageSize = OverGetImageSize_None)
    {
        mOverGetBlockSize = overGetBlockSize;
        mOverImageSize = overImageSize;
    }

    void setUpFunc(OverOpenDstFile overOpenDstFile)
    {
        mOverOpenDstFile = overOpenDstFile;
    }

    void tearDownFunc()
    {
        mOverGetBlockSize = OverGetBlockSize_None;
        mOverImageSize = OverGetImageSize_None;
        mOverOpenDstFile = OverOpenDstFile_None;
    }

    void cleanBlkDev()
    {
        FILE* f = popen(
            "cd vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo"
            " && ./init_files.blkdev.sh", "r");
        ASSERT_NE(f, nullptr);
        if (f != nullptr) {
            const size_t bufLen = 512;
            char buf[bufLen] = { 0 };
            (void)fread(buf, 1, bufLen, f);
            buf[bufLen - 1UL] = '\0';
            (void)fprintf(stderr, "cleanBlkDev: %s\n", buf);
            pclose(f);
        }
    }

    void cleanBackupTmp()
    {
        FILE* f = popen(
            "cd vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo"
            " && ./init_files.backuptmp.sh", "r");
        ASSERT_NE(f, nullptr);
        if (f != nullptr) {
            const size_t bufLen = 512;
            char buf[bufLen] = { 0 };
            (void)fread(buf, 1, bufLen, f);
            buf[bufLen - 1UL] = '\0';
            (void)fprintf(stderr, "cleanBackupTmp: %s\n", buf);
            pclose(f);
        }
    }

    void initialize()
    {
        MeDevInfoDevice::initialize(mMeDevInfoConfig);
    }

protected:

    virtual const char* getSource(OverGetBlockSize overGetBlockSize = OverGetBlockSize_512)
    {
        switch(overGetBlockSize) {
            case OverGetBlockSize_256:
                return "vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo/blkdev.part.256";
            case OverGetBlockSize_4096:
                return "vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo/blkdev.part.4096";
            default:
                return "vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo/blkdev.part.512";
        }
    }

    virtual const char* getSourceEmptyFile()
    {
        return "vendor/melco/nativeservice/DiagDaemon/test/res/medevinfo/blkdev.part.empty";
    }

    virtual int getBlockSize(int fd, uint32_t& blockSize)
    {
        switch (mOverGetBlockSize) {
            case OverGetBlockSize_0:
            case OverGetBlockSize_1:
            case OverGetBlockSize_512:
            case OverGetBlockSize_4096:
                blockSize = mOverGetBlockSize;
                return 0;
            case OverGetBlockSize_None:
            default:
                return MeDevInfoDevice::getBlockSize(fd, blockSize);
        }
    }

    uint32_t getImageSize()
    {
        switch (mOverImageSize) {
            case OverGetImageSize_1:
            case OverGetImageSize_4_512:
                return mOverImageSize;
            case OverGetImageSize_None:
            default:
                return MeDevInfoDevice::getImageSize();
        }
    }

protected:
    virtual FILE* openDstFile(const std::string& destination, bool isAlwaysNew)
    {
        if (mOverOpenDstFile == OverOpenDstFile_As_a)
            return fopen(destination.c_str(), "a");
        else
            return MeDevInfoDevice::openDstFile(destination, isAlwaysNew);
    }

    std::shared_ptr<MeDevInfoConfigMock> mMeDevInfoConfig;

private:
    OverGetBlockSize mOverGetBlockSize;
    OverImageSize mOverImageSize;
    OverOpenDstFile mOverOpenDstFile;
};

class MeDevInfoDeviceTest : public ::testing::Test, public MeDevInfoDevice
{
public:
    MeDevInfoDeviceTest() :
        mFd(0),
        mBlockSize(0),
        mBlockSizeRv(0),
        mMeDevInfoConfig(std::shared_ptr<MeDevInfoConfigMock>(new MeDevInfoConfigMock()))
    {
        initialize();
    }

    void setUp(int fd, int blockSize = 0, int blockSizeRv = 0)
    {
        mFd = fd;
        mBlockSize = blockSize;
        mBlockSizeRv = blockSizeRv;
    }

    void tearDown()
    {
        mFd = 0;
        mBlockSize = 0;
        mBlockSizeRv = 0;
    }

    void initialize()
    {
        MeDevInfoDevice::initialize(mMeDevInfoConfig);
    }

protected:
    virtual int openDevice() { return mFd; }
    virtual int getBlockSize(int, uint32_t& blockSize)
    {
        blockSize = mBlockSize;
        return mBlockSizeRv;
    }
    virtual void closeDevice(int) { }

private:
    int mFd;
    int mBlockSize;
    int mBlockSizeRv;
    std::shared_ptr<MeDevInfoConfigMock> mMeDevInfoConfig;
};

// Just do coverage of destructor call
TEST_F(MeDevInfoDeviceTest_Base, Test_Destructor_1)
{
    MeDevInfoDevice* dev = new MeDevInfoDevice();
    delete dev;

    IMeDevInfoConfig* config = new MeDevInfoConfig();
    delete config;
}

// Just test that device path is valid
TEST_F(MeDevInfoDeviceTest_Base, Test_DevicePath_2)
{
    std::shared_ptr<IMeDevInfoConfig> config(new MeDevInfoConfig());
    const char* path = config->getMeDevInfoPath();
    ASSERT_NE(path, nullptr);
    size_t len = strlen(path);
    ASSERT_NE(len, 0);
}

// Just test that image size of me-devinfo is valid
TEST_F(MeDevInfoDeviceTest_Base, Test_ImageSize_3)
{
    uint32_t imageSize = getImageSize();
    ASSERT_GT(imageSize, 0);
    ASSERT_LT(imageSize, std::numeric_limits<uint32_t>::max());
}

// Check correctness of partition size value
TEST_F(MeDevInfoDeviceTest_BaseBlkDev, Test_PartionSize_4)
{
    int partitionSize = getPartionSize();
    // Device is not initialized - partition size is 0
    ASSERT_EQ(partitionSize, 0);

    OverGetBlockSize overGetBlockSize = OverGetBlockSize_0;
    setUpFunc(overGetBlockSize);
    initialize();
    partitionSize = getPartionSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_0);

    overGetBlockSize = OverGetBlockSize_1;
    setUpFunc(overGetBlockSize);
    initialize();
    partitionSize = getPartionSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_1);

    overGetBlockSize = OverGetBlockSize_512;
    setUpFunc(overGetBlockSize);
    initialize();
    partitionSize = getPartionSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_512);

    overGetBlockSize = OverGetBlockSize_4096;
    setUpFunc(overGetBlockSize);
    initialize();
    partitionSize = getPartionSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_4096);
}

// Test block size and some coverage around it
TEST_F(MeDevInfoDeviceTest_BaseBlkDev, Test_BlockSize_Origin_5)
{
    // Note: test-case is just to fill coverity and we can't get
    // a block size of a file instead of block device
    int fd = openDevice();
    ASSERT_GT(fd, 0);
    uint32_t blkSize = 0;

    OverGetBlockSize overGetBlockSize = OverGetBlockSize_None;
    setUpFunc(overGetBlockSize);
    int blkSizeRv = getBlockSize(fd, blkSize);
    ASSERT_EQ(blkSizeRv, -1);
    ASSERT_EQ(blkSize, 0);

    closeDevice(fd);
    // just branch coverity:
    closeDevice(0);
}

// Test partition storing (failing cases)
TEST_F(MeDevInfoDeviceTest_BaseBlkDev, Test_StorePartion_Fails_6)
{
    const std::string source = getSource();
    const std::string sourceInvalid_Empty = "";
    const std::string sourceInvalid_NoPath = "some/invalid/path";

    OverGetBlockSize overGetBlockSize = OverGetBlockSize_512;
    setUpFunc(overGetBlockSize);
    initialize();
    int partitionSize = getPartionSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_512);

    int partition = 0; // invalid partition
    bool storePartRv = storePartition(partition, source);
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef(), mMeDevInfoConfig->getMeDevInfoPath());

    uint32_t partitionsAvailable =
        (getImageSize() - mMeDevInfoConfig->getImageOffset()) / getPartionSize();
    ASSERT_GT(partitionsAvailable, 0);
    ASSERT_LT(partitionsAvailable, std::numeric_limits<uint32_t>::max());

    partition = partitionsAvailable + 1; // invalid: max possible partition + 1
    storePartRv = storePartition(partition, source);
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef(), mMeDevInfoConfig->getMeDevInfoPath());

    partition = std::numeric_limits<uint32_t>::max(); // invalid: max possible value of type
    storePartRv = storePartition(partition, source);
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef(), mMeDevInfoConfig->getMeDevInfoPath());

    partition = 1; // valid: first partition
    storePartRv = storePartition(partition, sourceInvalid_Empty); // invalid: path is empty
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef(), mMeDevInfoConfig->getMeDevInfoPath());

    partition = 1; // valid: first partition
    storePartRv = storePartition(partition, sourceInvalid_NoPath); // invalid: path is broken
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef(), mMeDevInfoConfig->getMeDevInfoPath());

    // Just coverage of branch/lines (error of file reading)
    overGetBlockSize = OverGetBlockSize_1;
    setUpFunc(overGetBlockSize);
    initialize();
    partitionSize = getPartionSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_1);
    partition = 1; // valid: first partition
    storePartRv = storePartition(partition, getSourceEmptyFile());
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef(), mMeDevInfoConfig->getMeDevInfoPath());

    // Just coverage of branch/lines (error of dst file opening)
    overGetBlockSize = OverGetBlockSize_512;
    OverImageSize overImageSize = OverGetImageSize_4_512;
    setUpFunc(overGetBlockSize, overImageSize);
    initialize();
    partitionSize = getPartionSize();
    int imageSize = getImageSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_512);
    ASSERT_EQ(imageSize, OverGetImageSize_4_512);
    partition = 1; // valid: first partition

    storePartRv = store(1, 0, source, partition, mMeDevInfoConfig->getImageOffset(), "", false);
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef(), mMeDevInfoConfig->getMeDevInfoPath());

    // coverage of src file seeking error case
    storePartRv = store(1, OverGetImageOffset_Invalid, source,
        partition, mMeDevInfoConfig->getImageOffset(), mMeDevInfoConfig->getMeDevInfoPath(), false);
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef(), mMeDevInfoConfig->getMeDevInfoPath());
}

// Test partition storing (successful cases)
TEST_F(MeDevInfoDeviceTest_BaseBlkDev, Test_StorePartion_Successes_7)
{
    cleanBlkDev();
    cleanBackupTmp();
    OverGetBlockSize overGetBlockSize = OverGetBlockSize_512;
    OverImageSize overImageSize = OverGetImageSize_4_512;
    uint32_t partitionsAvailableRef = OverGetImageSize_4_512 / OverGetBlockSize_512;

    setUpFunc(overGetBlockSize, overImageSize);
    initialize();

    int partitionSize = getPartionSize();
    int imageSize = getImageSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_512);
    ASSERT_EQ(imageSize, OverGetImageSize_4_512);

    /**/
    int partition = 2; // valid: 2nd partition
    std::string source = getSource(OverGetBlockSize_256);
    bool storePartRv = storePartition(partition, source);
    ASSERT_TRUE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef_b512_s256_p2(),
        mMeDevInfoConfig->getMeDevInfoPath());

    storePartRv = storePartitionTmp(partition);
    ASSERT_TRUE(storePartRv);
    ASSERT_FILE_EQ_PARTIONS(getMeDevInfoPathRef_b512_s256_p2(),
        mMeDevInfoConfig->getBackupTmpPath(), partition, 1, partitionSize);
    /**/
    cleanBlkDev();
    cleanBackupTmp();
    source = getSource();

    uint32_t partitionsAvailable =
            (imageSize - mMeDevInfoConfig->getImageOffset()) / partitionSize;
    ASSERT_EQ(partitionsAvailable, partitionsAvailableRef);
    partition = partitionsAvailable; // valid: max possible partition
    storePartRv = storePartition(partition, source);
    ASSERT_TRUE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef_b512_s512_pLast(), mMeDevInfoConfig->getMeDevInfoPath());

    storePartRv = storePartitionTmp(partition);
    ASSERT_TRUE(storePartRv);
    ASSERT_FILE_EQ_PARTIONS(getMeDevInfoPathRef_b512_s512_pLast(),
        mMeDevInfoConfig->getBackupTmpPath(), partition, 1, partitionSize);

    partition = 2; // valid: 2nd partition
    source = getSource(OverGetBlockSize_256);
    storePartRv = storePartition(partition, source);
    ASSERT_TRUE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef_b512_s512_pLast__s256_p2(),
        mMeDevInfoConfig->getMeDevInfoPath());

    storePartRv = storePartitionTmp(partition);
    ASSERT_TRUE(storePartRv);
    ASSERT_FILE_EQ_PARTIONS(getMeDevInfoPathRef_b512_s256_p2(),
        mMeDevInfoConfig->getBackupTmpPath(), partition, 1, partitionSize);
}

// Test partition storing (successful case when size of source is bigger than partition size)
TEST_F(MeDevInfoDeviceTest_BaseBlkDev, Test_StorePartion_SourceBiggerSize_8)
{
    cleanBlkDev();
    // big size of source (greater than block size)
    const std::string source = getSource(OverGetBlockSize_4096);
    OverGetBlockSize overGetBlockSize = OverGetBlockSize_512;
    OverImageSize overImageSize = OverGetImageSize_4_512;

    setUpFunc(overGetBlockSize, overImageSize);
    initialize();

    int partitionSize = getPartionSize();
    int imageSize = getImageSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_512);
    ASSERT_EQ(imageSize, OverGetImageSize_4_512);

    int partition = 1; // valid: first partition
    bool storePartRv = storePartition(partition, source);
    ASSERT_TRUE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef_b512_s4096_p1(), mMeDevInfoConfig->getMeDevInfoPath());
}

// Test partition storing (successful case when size of source is smaller than partition size)
// TOCLARIFY: should padding be applied (with value 0)?
TEST_F(MeDevInfoDeviceTest_BaseBlkDev, Test_StorePartion_SourceSmallerSize_9)
{
    cleanBlkDev();
    // small size of source (smaller than block size)
    const std::string source = getSource();
    OverGetBlockSize overGetBlockSize = OverGetBlockSize_4096;
    OverImageSize overImageSize = OverGetImageSize_4_512;

    setUpFunc(overGetBlockSize, overImageSize);
    initialize();

    int partitionSize = getPartionSize();
    int imageSize = getImageSize();
    ASSERT_EQ(partitionSize, overGetBlockSize);
    ASSERT_EQ(imageSize, OverGetImageSize_4_512);

    int partition = 1; // valid: first partition
    bool storePartRv = storePartition(partition, source);
    ASSERT_TRUE(storePartRv);
    ASSERT_FILE_EQ(getMeDevInfoPathRef_b4096_s512_p1(), mMeDevInfoConfig->getMeDevInfoPath());
}

TEST_F(MeDevInfoDeviceTest_BaseBlkDev, Test_StorePartionTmp_Fails_10)
{
    cleanBackupTmp();
    OverGetBlockSize overGetBlockSize = OverGetBlockSize_512;
    setUpFunc(overGetBlockSize);
    initialize();
    int partitionSize = getPartionSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_512);

    int partition = 0; // invalid partition
    bool storePartRv = storePartitionTmp(partition);
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getBackupTmpPathRef(), mMeDevInfoConfig->getBackupTmpPath());

    uint32_t partitionsAvailable =
        (getImageSize() - mMeDevInfoConfig->getImageOffset()) / getPartionSize();
    ASSERT_GT(partitionsAvailable, 0);
    ASSERT_LT(partitionsAvailable, std::numeric_limits<uint32_t>::max());

    partition = partitionsAvailable + 1; // invalid: max possible partition + 1
    storePartRv = storePartitionTmp(partition);
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getBackupTmpPathRef(), mMeDevInfoConfig->getBackupTmpPath());

    partition = std::numeric_limits<uint32_t>::max(); // invalid: max possible value of type
    storePartRv = storePartitionTmp(partition);
    ASSERT_FALSE(storePartRv);
    ASSERT_FILE_EQ(getBackupTmpPathRef(), mMeDevInfoConfig->getBackupTmpPath());

    partition = 2; // valid: first partition
    mMeDevInfoConfig->setUp(OverFilePath_Empty); // invalid: path is empty
    storePartRv = storePartitionTmp(partition);
    ASSERT_FALSE(storePartRv);
    mMeDevInfoConfig->setUp(OverFilePath_None); // valid: reset to the original path
    ASSERT_FILE_EQ(getBackupTmpPathRef(), mMeDevInfoConfig->getBackupTmpPath());

    partition = 1; // valid: first partition
    mMeDevInfoConfig->setUp(OverFilePath_Invalid); // invalid: path is broken
    storePartRv = storePartitionTmp(partition);
    ASSERT_FALSE(storePartRv);
    mMeDevInfoConfig->setUp(OverFilePath_None); // valid: reset to the original path
    ASSERT_FILE_EQ(getBackupTmpPathRef(), mMeDevInfoConfig->getBackupTmpPath());
}

// Check correctness of call openDstFile() execution
TEST_F(MeDevInfoDeviceTest_BaseBlkDev, Test_openDstFile_Mocks_11)
{
    const std::string source = getSource();
    OverGetBlockSize overGetBlockSize = OverGetBlockSize_512;
    OverImageSize overImageSize = OverGetImageSize_4_512;
    OverOpenDstFile overOpenDstFile = OverOpenDstFile_As_a;
    OverImageOffset overImageOffset = OverGetImageOffset_Invalid;

    setUpFunc(overGetBlockSize, overImageSize);
    setUpFunc(overOpenDstFile);
    mMeDevInfoConfig->setUp(overImageOffset);
    initialize();

    int partitionSize = getPartionSize();
    int imageSize = getImageSize();
    ASSERT_EQ(partitionSize, OverGetBlockSize_512);
    ASSERT_EQ(imageSize, OverGetImageSize_4_512);

    int partition = 1; // valid: first partition
    bool storePartRv = storePartition(partition, source);
    ASSERT_FALSE(storePartRv);
    mMeDevInfoConfig->tearDown();
    ASSERT_FILE_EQ(getMeDevInfoPathRef(), mMeDevInfoConfig->getMeDevInfoPath());
}

// Just clean potential changes in the files
TEST_F(MeDevInfoDeviceTest_BaseBlkDev, Test_Clean_12)
{
    cleanBlkDev();
}

// Check correctness of call readBlockSize() execution
TEST_F(MeDevInfoDeviceTest, Test_BlockSize_Mocks_13)
{
    int fd = 0; // invalid fd
    setUp(fd);
    initialize();
    ASSERT_EQ(getPartionSize(), 0);
    tearDown();

    fd = -1; // invalid fd
    setUp(fd);
    initialize();
    ASSERT_EQ(getPartionSize(), 0);

    fd = 1; // valid fd
    uint32_t blockSize = OverGetBlockSize_512; // valid blk size
    uint32_t blockSizeRv = 0; // valid blk size return value
    setUp(fd, blockSize, blockSizeRv);
    initialize();
    ASSERT_EQ(getPartionSize(), OverGetBlockSize_512);

    fd = 1; // valid fd
    blockSize = OverGetBlockSize_512; // valid blk size
    blockSizeRv = -1; // error blk size return value
    setUp(fd, blockSize, blockSizeRv);
    initialize();
    ASSERT_EQ(getPartionSize(), 0);
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

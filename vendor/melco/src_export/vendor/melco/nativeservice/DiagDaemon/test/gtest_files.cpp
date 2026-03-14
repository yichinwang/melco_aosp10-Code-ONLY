/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "gtest_files.h"

#include <sys/stat.h>
#include <vector>
#include <cstdio>

FILE* openFile(const char* file)
{
    return fopen(file, "rb");
}

int64_t getSize(const char* file)
{
    struct stat statFile;
    int64_t result = -1;

    if (stat(file, &statFile) != 0) return result;

    result = statFile.st_size;
    // fprintf(stderr, "file: %s, size: %lld\n", file, (long long)statFile.st_size);
    return result;
}

bool seekFile(FILE* file, long int seekOffset)
{
    return fseek(file, seekOffset, SEEK_SET) == 0;
}

void getContent(std::vector<unsigned char> bufFile, FILE* file)
{
    std::vector<unsigned char>::size_type size = bufFile.size();
    ASSERT_GT(size, 0);

    const size_t readBytes = fread(&bufFile[0], 1, size, file);
    if (readBytes == 0U) {
        bufFile.clear();
    } else {
        bufFile.resize(readBytes);
    }
}

void checkContent(FILE* file1, uint64_t sizeFile1, FILE* file2, uint64_t sizeFile2)
{
    bool check = sizeFile1 <= 0 || sizeFile2 <= 0 || sizeFile1 != sizeFile2;
    if (check == true) {
        (void)fclose(file2);
        (void)fclose(file1);
        ASSERT_FALSE(check);
        return;
    }

    std::vector<unsigned char> bufFile1(sizeFile1);
    std::vector<unsigned char> bufFile2(sizeFile2);

    size_t readBytes1 = fread(&bufFile1[0], 1, sizeFile1, file1);
    if (readBytes1 == 0) {
        fclose(file2);
        fclose(file1);
        ASSERT_GT(readBytes1, 0);
        return;
    }

    size_t readBytes2 = fread(&bufFile2[0], 1, sizeFile2, file2);
    if (readBytes2 == 0) {
        fclose(file2);
        fclose(file1);
        ASSERT_GT(readBytes2, 0);
        return;
    }

    if (readBytes1 != readBytes2) {
        fclose(file2);
        fclose(file1);
        ASSERT_EQ(readBytes1, readBytes2);
        return;
    }

    check = bufFile1 == bufFile2;
    if (check == false) {
        fclose(file2);
        fclose(file1);
    }
    ASSERT_TRUE(check);
}


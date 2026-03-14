/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <cstring>
#include <fstream>
#include <ftw.h>
#include <iostream>
#include <sstream>
#include <string>
#include <vector>

std::vector<uint8_t> readData(const std::string& path)
{
    std::ifstream input(path, std::ios::binary);
    std::vector<uint8_t> buffer((std::istreambuf_iterator<char>(input)),
                                (std::istreambuf_iterator<char>()));

    return buffer;
}

std::string getContent(const std::string& path)
{
    std::stringstream content;
    std::string ext = path.substr(path.find_last_of(".") + 1);
    std::vector<uint8_t> buffer;

    if (ext == "byte") {
        content << static_cast<int>(readData(path).at(0));
    }
    else if (ext == "str") {
        buffer = readData(path);
        content << std::string(buffer.begin(), buffer.end());
    }
    else if (ext == "arr") {
        buffer = readData(path);
        for (auto const& num : buffer) {
            content << "0x" << std::hex << std::uppercase << static_cast<int>(num) << " ";
        }
    }
    else if (ext == "int") {
        content << *reinterpret_cast<int32_t const*>(readData(path).data());
    }
    else {
        content << __func__ << " error: invalid type" << std::endl;
    }

    return content.str();
}

int doShowAll(const char* fpath, const struct stat*, int tflag, struct FTW*)
{
    if (tflag == FTW_F)  // only files
    {
        std::cout << fpath << ":" << getContent(fpath) << std::endl;
    }

    return 0;  // To tell nftw() to continue
}

int main(int ac, char* av[])
{
    int ret = 0;
    int flags = FTW_PHYS | FTW_DEPTH;
    int maxDirs = 16;

    if (ac >= 2) {
        for (int i = 1; (i < ac) && (ret != -1); i++) {
            ret = nftw(av[i], doShowAll, maxDirs, flags);
        }
    }
    else {
        ret = nftw("/mnt/vendor/vehicledefcfg/", doShowAll, maxDirs, flags);
    }

    return ret;
}

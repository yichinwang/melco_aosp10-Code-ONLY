/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file sxm_pal_io.c
 * \author Alexander Pylchagin
 * \date 05/13/2020
 *
 * PAL I/O Related to the Directories Implementation
 *
 ******************************************************************************/

#include <errno.h>
#include <stdarg.h>
#include <stdio.h>
#include <string.h>
#include <sys/stat.h>

#ifdef WIN32
#   include <Windows.h>
#   include <io.h>
#   include <sys/types.h>
#   include <direct.h>
#else
#   include <sys/types.h>
#   include <dirent.h>
#   include <unistd.h>
#   include <sys/select.h>
#endif

#include "sxm_pal_posix.h"

 /* Defines help macros */
#ifdef WIN32
#   define os_unlink(_path) (_unlink((_path)))
#   define os_stat_isdir(_str_stat) ((S_IFDIR & (_str_stat).st_mode) == S_IFDIR)
#   define os_mkdir(_path)  (_mkdir((_path)))
#   define os_rmdir(_path)  (_rmdir((_path)))
#   define os_opendir(_path)  (pal_dirio_win32_opendir(_path))
#   define os_readdir(_dir)   (pal_dirio_win32_readdir(_dir))
#   define os_rewinddir(_dir) (pal_dirio_win32_rewinddir(_dir))
#   define os_closedir(_dir)  (pal_dirio_win32_closedir(_dir))
#   define OS_DIR            PalDirIoDir_t
#   define OS_DIRENT         PalDirIoDirent_t
#   define OS_MAX_PATH (MAX_PATH)
#else
#   define os_unlink(_path) (unlink((_path)))
#   define os_stat_isdir(_str_stat) (S_ISDIR((_str_stat).st_mode))
#   define os_mkdir(_path)  (mkdir((_path), 0777))
#   define os_rmdir(_path)  (rmdir((_path)))
#   define os_opendir(_path)  (opendir(_path))
#   define os_readdir(_dir)   (readdir(_dir))
#   define os_rewinddir(_dir) (rewinddir(_dir))
#   define os_closedir(_dir)  (closedir(_dir))
#   define OS_DIR            DIR
#   define OS_DIRENT         struct dirent
#   define OS_MAX_PATH (PATH_MAX)
#endif

/** This macro does the check if the process can continue based on the
 * current \p _rc and \p _data
 */
#define PAL_NTFW_ISOK(_rc, _data) \
    (((_rc) == SXM_PAL_NFTW_CBR_CONTINUE) || \
     (((_data)->ignoreErrors == SXM_PAL_TRUE) && ((_rc) != SXM_PAL_NFTW_CBR_FATAL)))

/* \name Utility data types
 * @{
 */
/** Defines the \p sxm_ntfw working instance */
typedef struct pal_dirio_ntfw_struct {
    SXMPalNftwCallback callback; //!< User defined callback
    void* arg; //!< Callback's argument
    unsigned int flags; //!< The initial call flags
    /** Keeps the decoded flag #SXM_PAL_NFTW_F_IGNORE_ERROR from
     * \ref PalDirIoNtfwData_t::flags
     */
    SXM_PAL_BOOL ignoreErrors;
} PalDirIoNtfwData_t;

#ifdef WIN32
/** Represents the directory entry */
typedef struct pal_dirio_dirent_t {
    SXMPalNftwType_t d_type; //!< Type of file
    char *d_name; //!< Null-terminated filename */
} PalDirIoDirent_t;

/** The directory stream */
typedef struct pal_dirio_dir_t {
    intptr_t handle; //!< A unique search handle
    struct _finddata_t info; //!< File information buffer.
    PalDirIoDirent_t result;
    char name[1]; //!< The directory name start from here
} PalDirIoDir_t;

/** Defiles invalid handle value */
#define PAL_DIRIO_HANDLE_INVALID ((intptr_t)-1)

#endif /* WIN32 */
/** @} */

/* Forward declaration */
#ifdef WIN32
static OS_DIR* pal_dirio_win32_opendir(const char *name);
static int pal_dirio_win32_closedir(OS_DIR *dir);
static void pal_dirio_win32_rewinddir(OS_DIR *dir);
static OS_DIRENT* pal_dirio_win32_readdir(OS_DIR *dir);
#endif
static SXMPalNftwType_t pal_ntfw_type_is(char* path, size_t path_size, size_t size, const OS_DIRENT *pdir);
static int pal_ntfw_recursive(char *path, const size_t path_len, const size_t size, const OS_DIRENT *pdir, PalDirIoNtfwData_t *data);
static int pal_dir_rmdir_callback(const char* path, SXMPalNftwType_t type, void* arg);

#ifdef WIN32

/** The function opens a directory stream corresponding to the directory name,
 * and returns a pointer to the directory stream.  The stream is positioned at
 * the first entry in the directory.
 *
 * \param[in]   name  The path name for the directory to open.
 * \result Structure containing directory information or \p NULL if the
 *         directory is not found.
 */
static OS_DIR* pal_dirio_win32_opendir(const char *name) {
    OS_DIR* dir = NULL;

    if ((name != NULL) && (name[0] != '\0')) {
        const size_t base_length = strlen(name);
        /* search pattern must end with suitable wild card */
        const char* const mask = strchr("/\\", name[base_length - 1]) ? "*" : "/*";
        const size_t name_len = base_length + strlen(mask) + 1U;
        dir = (OS_DIR*)sxm_calloc(1U, sizeof(OS_DIR) + name_len);
        if (dir != NULL) {
            (void)sxm_snprintf(&dir->name[0], name_len, "%s%s", name, mask);
            dir->handle = _findfirst(dir->name, &dir->info);
            if (dir->handle != PAL_DIRIO_HANDLE_INVALID) {
                dir->result.d_name = NULL;
            }
            else {
                sxm_free(dir);
                dir = NULL;
                errno = EFAULT;
            }
        }
        else {
            sxm_free(dir);
            dir = NULL;
            errno = ENOMEM;
        }
    }
    else {
        errno = EINVAL;
    }

    return dir;
}

/** The function closes the directory stream previous opened via \ref pal_dirio_win32_opendir
 *
 * \param[in] dir pointer the directory stream to close.
 *
 * \retval 0 Success,
 * \retval -1 Error trying to close the directory.
 */
static int pal_dirio_win32_closedir(OS_DIR *dir) {
    int result = SXM_PAL_POSIX_FAIL;
    if (dir != NULL) {
        if (dir->handle != PAL_DIRIO_HANDLE_INVALID) {
            result = _findclose(dir->handle);
        }
        sxm_free(dir);
    }

    /* map all errors to EBADF */
    if (result == SXM_PAL_POSIX_FAIL) {
        errno = EBADF;
    }
    return result;
}

/** This function returns a pointer to a directory entry structure representing
 * the next directory entry in the directory stream
 *
 * \param[in] dir pointer the directory stream to read.
 *
 * \result returns a pointer to a directory entry structure or \p NULL if no more
 *         entries available.
 */
static OS_DIRENT* pal_dirio_win32_readdir(OS_DIR *dir) {
    OS_DIRENT *result;
    if ((dir != NULL) && (dir->handle != PAL_DIRIO_HANDLE_INVALID)) {
        if (_findnext(dir->handle, &dir->info) != -1) {
            dir->result.d_name = &dir->info.name[0];
            if ((dir->info.attrib & _A_SUBDIR) == _A_SUBDIR) {
                dir->result.d_type = SXM_PAL_NFTW_D;
            }
            else {
                dir->result.d_type = SXM_PAL_NFTW_F;
            }
            result = &dir->result;
        }
        else {
            result = NULL;
        }
    }
    else {
        result = NULL;
        errno = EBADF;
    }

    return result;
}

/** This function resets the position of the directory stream to the beginning
 * of the directory.
 *
 * \param[in] dir pointer the directory stream to rewind.
 *
 */
void pal_dirio_win32_rewinddir(OS_DIR *dir) {
    if ((dir != NULL) && (dir->handle != PAL_DIRIO_HANDLE_INVALID)) {
        (void) _findclose(dir->handle);
        dir->handle = _findfirst(dir->name, &dir->info);
        dir->result.d_name = NULL;
    }
    else {
        errno = EBADF;
    }
    return;
}

#endif /* WIN32 */

/** The function finds the type of the directory entry.
 * On the very first step the check is done via \p pdir if
 * the platform provides that data. If the information is
 * not available the function uses the slowest check via \p stat
 * \param[in] path the base directory path
 * \param[in] path_size the length of the \p path string 
 * \param[in] size the overall buffer size addressed by \p path
 * \param[in] pdir the directory entry within the \p path
 */
static SXMPalNftwType_t pal_ntfw_type_is(char *path, size_t path_size, size_t size, const OS_DIRENT *pdir) {
    SXMPalNftwType_t d_type;
#ifdef WIN32
    (void)path;
    (void)path_size;
    (void)size;
    (void)pdir;
    /* Under windows we do know the type based on the win32 api, thus,
     * there is no need to re-check it. Just filter out special folders
     */
    if ((pdir->d_type == SXM_PAL_NFTW_D) &&
        ((strcmp(&pdir->d_name[0], ".") == 0) || (strcmp(&pdir->d_name[0], "..") == 0)))
    {
        d_type = SXM_PAL_NFTW_U;
    }
    else {
        d_type = pdir->d_type;
    }
#else
    
#   ifdef _DIRENT_HAVE_D_TYPE
    /* Based on the posix documentation this is not a mandatory
     * field and if it exists it may not be set properly, thus,
     * the code shall handle the DT_UNKNOWN type gracefully
     */
    switch (pdir->d_type) {
        case DT_DIR:
            d_type = SXM_PAL_NFTW_D;
            break;
        case DT_REG:
        case DT_LNK:
            d_type = SXM_PAL_NFTW_F;
            break;
        default:
            d_type = SXM_PAL_NFTW_U;
            break;
    }
#   else /* _DIRENT_HAVE_D_TYPE */
    d_type = SXM_PAL_NFTW_U;
#   endif /* _DIRENT_HAVE_D_TYPE */
    /* If not clear what is that let's do further check */
    if ((d_type == SXM_PAL_NFTW_U) || (d_type == SXM_PAL_NFTW_D)) {
        d_type = SXM_PAL_NFTW_U; /* reset it to U */
        if ((strcmp(&pdir->d_name[0], ".") != 0) && (strcmp(&pdir->d_name[0], "..") != 0)) {
            struct stat ss;
            if (sxm_snprintf(path + path_size, size - path_size, "/%s", &pdir->d_name[0]) != -1) {
                if (stat(path, &ss) == 0) {
                    d_type = os_stat_isdir(ss) ? SXM_PAL_NFTW_D : SXM_PAL_NFTW_F;
                }
                path[path_size] = '\0'; /* restore the buffer */
            }
        }
    }
#endif

    return d_type;
}

/** The recursive function to process the single folder.
 * The function utilizes the \p path memory with the total size \p size 
 * to compose the full file or folder path while providing via the \p data.callback alongside with
 * the \p data.arg as a user data
 */
static SXMPalNftwCallbackResult_t pal_ntfw_recursive(char *path,
                                                     const size_t path_len,
                                                     const size_t size,
                                                     const OS_DIRENT *pdir,
                                                     PalDirIoNtfwData_t *data)
{
    size_t update_path_len = path_len;
    OS_DIR* curr_dir;
    SXMPalNftwCallbackResult_t rc = SXM_PAL_NFTW_CBR_CONTINUE;

    /* Append the folder name */
    if (pdir != NULL) {
        const int result = sxm_snprintf(path + path_len, size - path_len, "/%s", &pdir->d_name[0]);
        if (result == -1) {
            return SXM_PAL_NFTW_CBR_FATAL;
        }
        update_path_len += (size_t)result;
    }

    curr_dir = os_opendir(path);
    if (curr_dir != NULL) {
        OS_DIRENT *curr;
        if ((data->flags & SXM_PAL_NFTW_F_REVERSE) == SXM_PAL_NFTW_F_NONE) {
            rc = data->callback(path, SXM_PAL_NFTW_D, data->arg);
            if (!PAL_NTFW_ISOK(rc, data)) {
                os_closedir(curr_dir);
                return rc;
            }
        }

        if ((data->flags & SXM_PAL_NFTW_F_REVERSE) == SXM_PAL_NFTW_F_NONE) {
            /* Process folders first to if the direct order has been requested */
            while (PAL_NTFW_ISOK(rc, data) && ((curr = os_readdir(curr_dir)) != NULL)) {
                if (pal_ntfw_type_is(path, update_path_len, size, curr) == SXM_PAL_NFTW_D) {
                    rc = pal_ntfw_recursive(path, update_path_len, size, curr, data);
                }
            }
            os_rewinddir(curr_dir); /* Reset the reading point */
        }
        /** Process files only */
        while (PAL_NTFW_ISOK(rc, data) && ((curr = os_readdir(curr_dir)) != NULL)) {
            if (pal_ntfw_type_is(path, update_path_len, size, curr) == SXM_PAL_NFTW_F) {
                if (sxm_snprintf(path + update_path_len, size - update_path_len, "/%s", &curr->d_name[0]) == -1) {
                    rc = SXM_PAL_NFTW_CBR_FATAL;
                }
                else {
                    rc = data->callback(path, SXM_PAL_NFTW_F, data->arg);
                    path[update_path_len] = '\0';
                }
            }
        }
        if (PAL_NTFW_ISOK(rc, data) && ((data->flags & SXM_PAL_NFTW_F_REVERSE) == SXM_PAL_NFTW_F_REVERSE)) {
            /* Process folder first to if the reverse order has been requested */
            os_rewinddir(curr_dir); /* Reset the reading point */
            while (PAL_NTFW_ISOK(rc, data) && ((curr = os_readdir(curr_dir)) != NULL)) {
                if (pal_ntfw_type_is(path, update_path_len, size, curr) == SXM_PAL_NFTW_D) {
                    rc = pal_ntfw_recursive(path, update_path_len, size, curr, data);
                }
            }
        }
        os_closedir(curr_dir);
    }
    else {
        PAL_PLOG_UTL("Failed to read %s (%s)", path, strerror(errno));
        rc = SXM_PAL_NFTW_CBR_FATAL;
    }
    if (PAL_NTFW_ISOK(rc, data) && ((data->flags & SXM_PAL_NFTW_F_REVERSE) == SXM_PAL_NFTW_F_REVERSE)) {
        rc = data->callback(path, SXM_PAL_NFTW_D, data->arg);
    }
    path[path_len] = '\0';

    return rc;

}

/** The callback function for the sxm_rmdir function to remove every folder and
 * file within the folder.
 * \param[in] path the file system object path
 * \param[in] type the file system object type
 * \param[in] arg the callback argument provided alongside with the callback
 * \retval SXM_PAL_NFTW_CBR_CONTINUE the object has been removed
 * \retval SXM_PAL_NFTW_CBR_ERROR failed to remove the object
 */
static SXMPalNftwCallbackResult_t pal_dir_rmdir_callback(const char *path, SXMPalNftwType_t type, void *arg) {
    SXMPalNftwCallbackResult_t rc = SXM_PAL_NFTW_CBR_ERROR;
    (void)arg;
    switch (type) {
        case SXM_PAL_NFTW_D:
            if (os_rmdir(path) == 0) {
                rc = SXM_PAL_NFTW_CBR_CONTINUE;
            }
            else {
                PAL_PLOG_UTL("Failed to remove folder %s (%s)", path, strerror(errno));
            }
            break;
        case SXM_PAL_NFTW_F:
            if (os_unlink(path) == 0) {
                rc = SXM_PAL_NFTW_CBR_CONTINUE;
            }
            else {
                PAL_PLOG_UTL("Failed to remove file %s (%s)", path, strerror(errno));
            }
            break;
        default:
            rc = SXM_PAL_NFTW_CBR_ERROR;
            break;
    }
    return rc;
}


/***************************************************************************//**
 * Own \p mkdir replica
 *******************************************************************************/
int sxm_mkdir(const char* path) {
    struct stat ss;
    int rc = SXM_PAL_POSIX_FAIL;
    if (stat(path, &ss) == 0) {
        if (os_stat_isdir(ss)) {
            rc = SXM_PAL_POSIX_OK;
        }
    }
    else if (errno == ENOENT) {
        /* in case of absence - create it */
        if (os_mkdir(path) != 0) {
            rc = (errno == EEXIST) ? SXM_PAL_POSIX_OK : SXM_PAL_POSIX_FAIL;
        }
        else {
            rc = SXM_PAL_POSIX_OK;
        }
    }
    return rc;
}

/** Walks through the directory tree that is located under the directory \p path
 * and calls the \p callback for every entry. By default, directories are handled
 * before the files and subdirectories they contain (preorder traversal).
 *
 * \note The function does recursive calls walk through every sub-folder's entries.
 *       Thus, make sure, the stack is enough for the structure the function should
 *       discover.
 * \note The order, which is used for reporting found files and folders, is not defined,
 *       thus, the function user should not rely on that.
 * Flags:
 *  -# #SXM_PAL_NFTW_F_NONE --  the default walk-through order.
 *  -# #SXM_PAL_NFTW_F_REVERSE -- the reverse order, where files are reported
 *                                before directories.
 *  -# #SXM_PAL_NFTW_F_IGNORE_ERROR -- ignore errors and keep deleting whatever is
 *                                      possible.
 *
 * \param[in] path the folder to walk through
 * \param[in] flags combination of flags
 * \param[in] callback the function to be called for each entry
 * \param[in] arg the callback's function argument
 * \retval 0 success
 * \retval -1 error
 */
int sxm_nftw(const char *path, unsigned int flags, SXMPalNftwCallback callback, void* arg) {
    struct stat ss;
    int rc;
    if ((path == NULL) || (callback == NULL)) {
        PAL_PLOG_UTL("Invalid argument(s)");
        rc = SXM_PAL_POSIX_FAIL;
    }
    else if (stat(path, &ss) != 0) {
        PAL_PLOG_UTL("Invalid path %s (%s)", path, strerror(errno));
        rc = SXM_PAL_POSIX_FAIL;
    }
    else if (!os_stat_isdir(ss)) {
        PAL_PLOG_UTL("Not a directory path %s", path);
        rc = SXM_PAL_POSIX_FAIL;
    }
    else {
        char *local_path = sxm_malloc(OS_MAX_PATH);
        if (local_path == NULL) {
            PAL_PLOG_UTL("Failed to allocate memory for %s", path);
            rc = SXM_PAL_POSIX_FAIL;
        }
        else {
            SXMPalNftwCallbackResult_t nftwRc;
            PalDirIoNtfwData_t data;
            const char *ppath = &path[strlen(path) - 1U];
            size_t path_len;

            /* Clean up the end from any slashes */
            while ((path <= ppath) && ((*ppath == '\\') || (*ppath == '/'))) {
                --ppath;
            }
            path_len = (size_t)(ppath - path) + 1U;
            memcpy(&local_path[0], path, path_len);
            local_path[path_len] = '\0';
            data.callback = callback;
            data.arg = arg;
            data.flags = flags;
            data.ignoreErrors =
                ((flags & SXM_PAL_NFTW_F_IGNORE_ERROR) == SXM_PAL_NFTW_F_IGNORE_ERROR) ?
                    SXM_PAL_TRUE : SXM_PAL_FALSE;
            nftwRc = pal_ntfw_recursive(local_path, path_len, OS_MAX_PATH, NULL, &data);
            rc = PAL_NTFW_ISOK(nftwRc, &data) ? SXM_PAL_POSIX_OK : SXM_PAL_POSIX_FAIL;
            sxm_free(local_path);
        }
    }
    return rc;
}

/** Removes folder by its name.
 * By default, the function mimics the regular \p rmdir where the folder should
 * have no files inside to be removed.
 * Flags:
 *   -# #SXM_PAL_RMDIR_F_NONE -- No specific flags
 *   -# #SXM_PAL_RMDIR_F_RECURSIVE -- is used if the recursive deletion is required.
 *   -# #SXM_PAL_RMDIR_F_IGNORE_ERROR -- ignore errors and keep deleting whatever is
 *                                       possible.
 * \note The function contains recursive calls to walk through every sub-folder's entries
 *       and remove them. Thus, make sure, the thread's stack is enough for the folder's tree
 *       which the function should remove.
 * \param[in] path the folder path to remove
 * \param[in] flags combination of flags
 * \retval 0 Success
 * \retval -1 Error detected
 */
int sxm_rmdir(const char* path, unsigned int flags) {
    int rc;
    if ((flags & SXM_PAL_RMDIR_F_RECURSIVE) == SXM_PAL_RMDIR_F_RECURSIVE) {
        unsigned int nftw_flags = SXM_PAL_NFTW_F_REVERSE;
        if ((flags & SXM_PAL_RMDIR_F_IGNORE_ERROR) == SXM_PAL_RMDIR_F_IGNORE_ERROR) {
            nftw_flags |= SXM_PAL_NFTW_F_IGNORE_ERROR;
        }
        rc = sxm_nftw(path, nftw_flags, &pal_dir_rmdir_callback, NULL);
    }
    else {
        rc = os_rmdir(path);
    }
    return ((flags & SXM_PAL_RMDIR_F_IGNORE_ERROR) == SXM_PAL_RMDIR_F_IGNORE_ERROR) ? SXM_PAL_POSIX_OK : rc;
}

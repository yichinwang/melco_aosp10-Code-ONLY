/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import java.util.List;

class NarrowDownAnalyzer {

    /**
     * 絞り込み条件を解析する.
     *
     * @param itemId 起点となるアイテムのID
     * @param categoryKind 起点から移動するカテゴリ種別
     * @return 絞り込み条件
     */
    @NarrowDownType
    static int analyze(CategoryListItem.Id itemId, @CategoryKind int categoryKind) {
        @NarrowDownType int parentNarrowDownCondition = analyzeNarrowDownConditionOfId(itemId);
        switch (parentNarrowDownCondition) {
            case NarrowDownType.NONE: {
                switch (categoryKind) {
                    case CategoryKind.ALBUM: {
                        return NarrowDownType.ALBUM;
                    }
                    case CategoryKind.ARTIST: {
                        return NarrowDownType.ARTIST;
                    }
                    case CategoryKind.GENRE: {
                        return NarrowDownType.GENRE;
                    }
                    case CategoryKind.PLAYLIST: {
                        return NarrowDownType.PLAYLIST;
                    }
                    case CategoryKind.SONG: {
                        return NarrowDownType.TRACK;
                    }
                    case CategoryKind.COMPOSER:
                    case CategoryKind.UNKNOWN:
                    default: {
                        return NarrowDownType.UNKNOWN;
                    }
                }
            }
            case NarrowDownType.ALBUM: {
                if (CategoryKind.SONG == categoryKind) {
                    return NarrowDownType.TRACK_IN_ALBUM;
                }
                return NarrowDownType.UNKNOWN;
            }
            case NarrowDownType.ALBUM_IN_ARTIST: {
                if (CategoryKind.SONG == categoryKind) {
                    return NarrowDownType.TRACK_IN_ALBUM_IN_ARTIST;
                }
                return NarrowDownType.UNKNOWN;
            }
            case NarrowDownType.ARTIST: {
                switch (categoryKind) {
                    case CategoryKind.ALBUM: {
                        return NarrowDownType.ALBUM_IN_ARTIST;
                    }
                    case CategoryKind.SONG: {
                        return NarrowDownType.TRACK_IN_ARTIST;
                    }
                    case CategoryKind.ARTIST:
                    case CategoryKind.COMPOSER:
                    case CategoryKind.GENRE:
                    case CategoryKind.PLAYLIST:
                    case CategoryKind.UNKNOWN:
                    default: {
                        return NarrowDownType.UNKNOWN;
                    }
                }
            }
            case NarrowDownType.GENRE: {
                if (CategoryKind.SONG == categoryKind) {
                    return NarrowDownType.TRACK_IN_GENRE;
                }
                return NarrowDownType.UNKNOWN;
            }
            case NarrowDownType.PLAYLIST: {
                if (CategoryKind.SONG == categoryKind) {
                    return NarrowDownType.TRACK_IN_PLAYLIST;
                }
                return NarrowDownType.UNKNOWN;
            }
            case NarrowDownType.TRACK_IN_ALBUM_IN_ARTIST:
            case NarrowDownType.TRACK_IN_ALBUM:
            case NarrowDownType.TRACK_IN_ARTIST:
            case NarrowDownType.TRACK_IN_GENRE:
            case NarrowDownType.TRACK_IN_PLAYLIST:
            case NarrowDownType.TRACK:
            case NarrowDownType.UNKNOWN:
            default: {
                return NarrowDownType.UNKNOWN;
            }
        }

    }

    /**
     * 指定アイテムの絞り込み条件を解析する.
     *
     * @param itemId アイテムID
     * @return 絞り込み条件
     */
    @NarrowDownType
    private static int analyzeNarrowDownConditionOfId(CategoryListItem.Id itemId) {
        List<Integer> categories = itemId.getCategories();

        switch (categories.get(0)) {
            case CategoryKind.ALBUM: {
                switch (categories.get(1)) {
                    case CategoryKind.SONG: {
                        return NarrowDownType.TRACK_IN_ALBUM;
                    }
                    default: {
                        return NarrowDownType.ALBUM;
                    }
                }
            }
            case CategoryKind.ARTIST: {
                switch (categories.get(1)) {
                    case CategoryKind.ALBUM: {
                        switch (categories.get(2)) {
                            case CategoryKind.SONG: {
                                return NarrowDownType.TRACK_IN_ALBUM_IN_ARTIST;
                            }
                            default: {
                                return NarrowDownType.ALBUM_IN_ARTIST;
                            }
                        }
                    }
                    case CategoryKind.SONG: {
                        return NarrowDownType.TRACK_IN_ARTIST;
                    }
                    default: {
                        return NarrowDownType.ARTIST;
                    }
                }
            }
            case CategoryKind.GENRE: {
                switch (categories.get(1)) {
                    case CategoryKind.SONG: {
                        return NarrowDownType.TRACK_IN_GENRE;
                    }
                    default: {
                        return NarrowDownType.GENRE;
                    }
                }
            }
            case CategoryKind.PLAYLIST: {
                switch (categories.get(1)) {
                    case CategoryKind.SONG: {
                        return NarrowDownType.TRACK_IN_PLAYLIST;
                    }
                    default: {
                        return NarrowDownType.PLAYLIST;
                    }
                }
            }
            case CategoryKind.SONG: {
                return NarrowDownType.TRACK;
            }
            default: {
                return NarrowDownType.NONE;
            }
        }
    }

}

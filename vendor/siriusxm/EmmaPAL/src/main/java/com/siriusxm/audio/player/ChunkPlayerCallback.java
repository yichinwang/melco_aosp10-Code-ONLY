package com.siriusxm.audio.player;

import android.media.AudioTrack;
import androidx.annotation.NonNull;
import com.siriusxm.audio.chunk.ChunkDetail;

public interface ChunkPlayerCallback {

    ChunkDetail nextChunk(AudioTrack audioTrack);

    void decoderStateChanged(DecoderState decoderState);

    void decoderThrewException(Exception exception);

    void markerReached();

    void chunkConsumed(ChunkDetail chunkDetail);

    void decoderFailedDecode(@NonNull ChunkDetail chunkDetail);
}

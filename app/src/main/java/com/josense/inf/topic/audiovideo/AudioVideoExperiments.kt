package com.josense.inf.topic.audiovideo

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.twotone.VolumeUp
import androidx.compose.material.icons.twotone.GraphicEq
import androidx.compose.material.icons.twotone.Mic
import androidx.compose.material.icons.twotone.PlayCircle
import com.josense.inf.data.experiment.Experiment
import com.josense.inf.data.experiment.ExperimentTopic

val AudioVideoExperiments = listOf(
    Experiment(
        id = "media_recorder",
        name = "MediaRecorder 录音",
        description = "从麦克风录音，直接编码为 AAC 并保存到 M4A",
        topic = ExperimentTopic.AudioVideo,
        icon = Icons.TwoTone.Mic,
        page = {
            RecorderPage(AAC_FILE, "AAC · 96 kbps · M4A", "MediaPlayer", ::recordAac)
        },
    ),
    Experiment(
        id = "audio_record",
        name = "AudioRecord 录音",
        description = "逐帧读取 16 位 PCM 采样，写入 WAV 文件",
        topic = ExperimentTopic.AudioVideo,
        icon = Icons.TwoTone.GraphicEq,
        page = {
            RecorderPage(PCM_FILE, "PCM 16 位 · WAV", "AudioPlayer 或 MediaPlayer", ::recordPcm)
        },
    ),
    Experiment(
        id = "media_player",
        name = "MediaPlayer 播放",
        description = "由系统解码并播放 M4A 或 WAV 音频",
        topic = ExperimentTopic.AudioVideo,
        icon = Icons.TwoTone.PlayCircle,
        page = { PlayerPage(supportsAac = true, play = ::playWithMediaPlayer) },
    ),
    Experiment(
        id = "audio_player",
        name = "AudioPlayer 播放",
        description = "通过 AudioTrack 流式写入并播放 PCM 采样",
        topic = ExperimentTopic.AudioVideo,
        icon = Icons.AutoMirrored.TwoTone.VolumeUp,
        page = { PlayerPage(supportsAac = false, play = AudioPlayer::play) },
    ),
)

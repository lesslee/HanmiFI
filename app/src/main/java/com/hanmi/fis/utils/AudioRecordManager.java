package com.hanmi.fis.utils;

import android.media.MediaRecorder;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.UUID;


public class AudioRecordManager {

    private MediaRecorder mMediaRecorder;
    private String mDir;
    private String mCurrentFilePath;

    private static AudioRecordManager mInstance;

    private boolean isPrepared = false;

    private boolean isRecording = false;

    private AudioRecordManager(String dir) {
        mDir = dir;
    }

    public String getCurrentFilePath() {
        return mCurrentFilePath;
    }


    public boolean isRecording() {
        return isRecording;
    }

    /**
     * 回调准备完毕
     */
    public interface AudioStateListener {
        void wellPrepared();
    }

    public AudioStateListener mListener;

    public void setOnAudioStateListener(AudioStateListener listener) {
        mListener = listener;
    }

    public static AudioRecordManager getInstance(String dir) {
        if (null == mInstance) {
            synchronized (AudioRecordManager.class) {
                if (null == mInstance) {
                    mInstance = new AudioRecordManager(dir);
                }
            }
        }
        return mInstance;
    }

    public void prepareAudio() {
        Log.d("LONG", "preparedAudio");
        try {
            isPrepared = false;
            File dir = new File(mDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String fileName = generateFileName();
            File file = new File(dir, fileName);

            Log.d("LONG", "the file name is " + fileName);

            mCurrentFilePath = file.getAbsolutePath();
            mMediaRecorder = new MediaRecorder();

            mMediaRecorder.setAudioEncodingBitRate(8000);
            // 设置输出文件
            mMediaRecorder.setOutputFile(file.getAbsolutePath());
            Log.d("LONG", "1");
            // 设置MediaRecorder的音频源为麦克风
            mMediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            Log.d("LONG", "2");
            // 设置音频格式 AMR_NB
//            mMediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.AMR_NB);
            mMediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.AAC_ADTS);
            Log.d("LONG", "3");
            // 设置音频的编码为AAC
//            mMediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mMediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            Log.d("LONG", "4");
            mMediaRecorder.prepare();
            Log.d("LONG", "5");
            mMediaRecorder.start();
            Log.d("LONG", "6");
            // 准备结束
            isPrepared = true;
            Log.d("LONG", "7");

            isRecording = true;

            if (mListener != null) {
                mListener.wellPrepared();
            }
        } catch (IOException e) {
            e.printStackTrace();
            isRecording = false;
        }

    }

    /**
     * 根据时间戳生成文件的名称
     *
     * @return
     */
    private String generateFileName() {
//        return UUID.randomUUID().toString() + ".amr";
        return new Date().getTime() + ".aac";
    }

    public int getVoiceLevel(int maxLevel) {
        if (isPrepared) {
            // mMediaRecorder.getMaxAmplitude() 1-32767
            try {
                return maxLevel * mMediaRecorder.getMaxAmplitude() / 32768 + 1;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return 1;
    }


    public void release() {
        if (mMediaRecorder != null) {
            mMediaRecorder.stop();
            mMediaRecorder.release();
            mMediaRecorder = null;
            isRecording = false;
        }
    }

    public void stop() {
        if (mMediaRecorder != null) {
            try {
                //录音时间非常短，停止时可能会导致异常
                isRecording = false;
                mMediaRecorder.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }


        }
    }

    /**
     * 释放资源 同时删除音频文件
     */
    public void cancel() {
        release();
        if (mCurrentFilePath != null) {
            File file = new File(mCurrentFilePath);
            file.delete();
            mCurrentFilePath = null;
            isRecording = false;
        }
    }
}
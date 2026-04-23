package com.hanmi.fis.utils;

import android.media.MediaPlayer;

public  final class AudioHelper {


    private static MediaPlayer mediaPlayer;

    public static long getDuration(String audioPath) {
        if (audioPath==null||audioPath.isEmpty())return 0;
        long duration=0L;
        MediaPlayer player = new MediaPlayer();
        try {
            player.setDataSource(audioPath);
            player.prepare();
            duration=player.getDuration();

        }catch (Exception e){
            e.printStackTrace();
        }
        if (player!=null){
            player.stop();
            player.reset();
            player.release();
        }

        return duration;
    }
}

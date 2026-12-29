package io.mapjhak.goosepatrol.components;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

/**
 * SfxMusic stores {@link com.badlogic.gdx.audio.Sound} objects for sound effects,
 * and a {@link com.badlogic.gdx.audio.Music} object for the music
 */
public class SfxMusic {
    private static int MASTER_VOLUME = 100;
    private static int MUSIC_VOLUME = 100;
    private static int SFX_VOLUME = 100;

    public static final Sound honk = Gdx.audio.newSound(Gdx.files.internal("sfx/honk.wav"));
    public static final Sound itemLand = Gdx.audio.newSound(Gdx.files.internal("sfx/item-land.wav"));
    public static final Sound itemThrow = Gdx.audio.newSound(Gdx.files.internal("sfx/item-throw.wav"));
    public static final Sound studentFluster = Gdx.audio.newSound(Gdx.files.internal("sfx/student-fluster.wav"));
    public static final Sound studentHit = Gdx.audio.newSound(Gdx.files.internal("sfx/student-hit.wav"));
    public static final Sound studentConsume = Gdx.audio.newSound(Gdx.files.internal("sfx/student-consume.wav"));
    public static final Sound rubber = Gdx.audio.newSound(Gdx.files.internal("sfx/rubber.wav"));
    public static final Sound coin = Gdx.audio.newSound(Gdx.files.internal("sfx/pickupMoney.wav"));
    public static final Sound achievementGet = Gdx.audio.newSound(Gdx.files.internal("sfx/achievement-get.wav"));

    public static final Music gameMusic = Gdx.audio.newMusic(Gdx.files.internal("music/gleese.wav"));


    public static void setMasterVolume(int volume) {
        MASTER_VOLUME = volume;
    }

    public static void changeMasterVolumeBy(int volume) {
        if ((MASTER_VOLUME + volume) <= 100 && (MASTER_VOLUME + volume) >= 0) {
            setMasterVolume(MASTER_VOLUME + volume);
        }
    }

    public static void setMusicVolume(int volume) {
        MUSIC_VOLUME = volume;
    }

    public static void changeMusicVolumeBy(int volume) {
        if ((MUSIC_VOLUME + volume) <= 100 && (MUSIC_VOLUME + volume) >= 0) {
            setMusicVolume(MUSIC_VOLUME + volume);
        }
    }

    public static void setSFXVolume(int volume) {
        SFX_VOLUME = volume;
    }

    public static void changeSFXVolumeBy(int volume) {
        if ((SFX_VOLUME + volume) <= 100 && (SFX_VOLUME + volume) >= 0) {
            setSFXVolume(SFX_VOLUME + volume);
        }
    }

    public static void playMusic(Music music, float volume) {
        music.setVolume(getMusicVolumeFloat() * getMasterVolumeFloat() * volume);
        music.play();
    }

    public static long playSFX(Sound sound, float volume) {
        return sound.play(getSfxVolumeFloat() * getMasterVolumeFloat() * volume);
    }

    public static int getMasterVolume() {
        return MASTER_VOLUME;
    }

    public static float getMasterVolumeFloat() {
        return ((float) MASTER_VOLUME) / 100;
    }

    public static int getMusicVolume() {
        return MUSIC_VOLUME;
    }

    public static float getMusicVolumeFloat() {
        return ((float) MUSIC_VOLUME) / 100;
    }

    public static long getSfxVolume() {
        return SFX_VOLUME;
    }

    public static float getSfxVolumeFloat() {
        return ((float) SFX_VOLUME) / 100;
    }
}

package com.smeshnyegolosa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class VoiceFxTest {

    @Test
    public void clampPitchKeepsRange() {
        assertEquals(0.5f, VoiceFx.clampPitch(-5f), 0.001f);
        assertEquals(2.0f, VoiceFx.clampPitch(99f), 0.001f);
        assertEquals(1.2f, VoiceFx.clampPitch(1.2f), 0.001f);
    }

    @Test
    public void clampRateKeepsRange() {
        assertEquals(0.5f, VoiceFx.clampRate(0f), 0.001f);
        assertEquals(2.0f, VoiceFx.clampRate(3f), 0.001f);
    }

    @Test
    public void presetsHaveFunnyVoices() {
        VoiceFx.Preset[] presets = VoiceFx.presets();
        assertTrue(presets.length >= 5);
        assertEquals("Обычный", presets[0].name);
        assertTrue(VoiceFx.preset("Бурундук").pitch > 1.0f);
        assertTrue(VoiceFx.preset("Монстр").pitch < 1.0f);
        assertEquals("Обычный", VoiceFx.preset("нет такого").name);
    }

    @Test
    public void commandTokenTakesFirstWord() {
        assertEquals("!колесо", VoiceFx.commandToken("  !Колесо  давай "));
        assertEquals("!задание", VoiceFx.commandToken("!ЗАДАНИЕ"));
        assertEquals("", VoiceFx.commandToken("   "));
        assertEquals("", VoiceFx.commandToken(null));
        assertEquals("привет", VoiceFx.commandToken("Привет, чат"));
    }
}

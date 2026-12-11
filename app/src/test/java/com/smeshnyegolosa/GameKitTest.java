package com.smeshnyegolosa;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class GameKitTest {

    @Test
    public void randomIndexStaysInBounds() {
        Random random = new Random(42);

        for (int i = 0; i < 100; i++) {
            int value = GameKit.randomIndex(5, random);
            assertTrue(value >= 0 && value < 5);
        }

        assertEquals(0, GameKit.randomIndex(0, random));
        assertEquals(0, GameKit.randomIndex(1, random));
    }

    @Test
    public void pickReturnsItemOrNull() {
        List<String> items = Arrays.asList("Роза", "Лев", "Кот");
        assertTrue(items.contains(GameKit.pick(items, new Random(7))));
        assertNull(GameKit.pick(Arrays.asList(), new Random(1)));
        assertNull(GameKit.pick(null, null));
    }

    @Test
    public void splitLinesSkipsEmptyAndComments() {
        List<String> lines = GameKit.splitLines(
                "Первое\n\n  # комментарий  \nВторое  \r\n");
        assertEquals(2, lines.size());
        assertEquals("Первое", lines.get(0));
        assertEquals("Второе", lines.get(1));
    }

    @Test
    public void joinLinesRoundTrip() {
        List<String> lines = Arrays.asList("А", "Б", "В");
        assertEquals("А\nБ\nВ", GameKit.joinLines(lines));
    }

    @Test
    public void commandsAreNormalized() {
        assertTrue(GameKit.isCommand("!колесо"));
        assertFalse(GameKit.isCommand("колесо"));
        assertFalse(GameKit.isCommand("!"));

        assertEquals("!колесо", GameKit.normalizeCommand(" Колесо "));
        assertEquals("!задание", GameKit.normalizeCommand("!Задание"));
        assertEquals("", GameKit.normalizeCommand("  "));
    }

    @Test
    public void spinFramesEndWithValidValue() {
        List<String> frames = VoiceFx.spinFrames(
                Arrays.asList("A", "B", "C"), 10, new Random(3));
        assertEquals(10, frames.size());
        assertNotNull(frames.get(frames.size() - 1));
    }
}

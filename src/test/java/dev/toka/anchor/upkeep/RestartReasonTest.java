package dev.toka.anchor.upkeep;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RestartReasonTest {
    @Test public void colourCodesAndLineBreaksAreRemoved() {
        assertEquals("套用更新 完成", RestartReason.clean("§c套用§l更新\n\r完成"));
    }

    @Test public void atSignsNeverSurvive() {
        String text = RestartReason.clean("@everyone ＠here @&role <@123> 維護");
        assertFalse(text.contains("@"));
        assertFalse(text.contains("＠"));
        assertTrue(text.contains("維護"));
    }

    @Test public void longTextIsCutToSixtyCharacters() {
        String text = RestartReason.clean("字".repeat(100));
        assertEquals(60, text.codePointCount(0, text.length()));
        assertEquals("a".repeat(60), RestartReason.clean("a".repeat(61)));
    }

    @Test public void cuttingNeverSplitsASurrogatePair() {
        String text = RestartReason.clean("😀".repeat(70));
        assertEquals(60, text.codePointCount(0, text.length()));
    }

    @Test public void blanksAreSqueezedAndEmptyFallsBack() {
        assertEquals("a b", RestartReason.clean("  a \t  b  "));
        assertEquals("例行更新", RestartReason.orDefault(null, "例行更新"));
        assertEquals("例行更新", RestartReason.orDefault("  §a \n @ ", "例行更新"));
        assertEquals("維護", RestartReason.orDefault("維護", "例行更新"));
    }
}

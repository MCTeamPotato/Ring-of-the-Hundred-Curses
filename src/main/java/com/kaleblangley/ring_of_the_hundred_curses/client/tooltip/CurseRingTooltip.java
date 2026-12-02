package com.kaleblangley.ring_of_the_hundred_curses.client.tooltip;

import com.kaleblangley.ring_of_the_hundred_curses.advancement.CurseAdvancementManager;
import com.kaleblangley.ring_of_the_hundred_curses.client.advancement.CurseAdvancementClient;
import com.kaleblangley.ring_of_the_hundred_curses.compat.EnigmaticLegacyCompat;
import com.kaleblangley.ring_of_the_hundred_curses.config.ModConfig;
import com.kaleblangley.ring_of_the_hundred_curses.config.ModConfigManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * 百咒之戒的悬浮提示。
 * <p>
 * 提示框高度固定：只显示 {@link #VIEW_LINES} 行正文，外加一条分隔线和一行页码。
 * 正文按 {@link #MAX_WIDTH} 像素宽手动换行，装不下的部分用鼠标滚轮翻页查看。
 */
public final class CurseRingTooltip {
    private static final String KEY_PREFIX = "tooltip.ring_of_the_hundred_curses.";
    private static final String ADVANCEMENT_PREFIX = "advancements.ring_of_the_hundred_curses.curses.";

    /** 每行正文的最大宽度（像素）。 */
    private static final int MAX_WIDTH = 176;
    /** 正文可视行数，决定提示框高度。 */
    private static final int VIEW_LINES = 8;
    /** 悬停结束后多久重置到第一页。 */
    private static final long HOVER_TIMEOUT_MS = 250L;

    private static List<Component> document = List.of();
    private static Component rule = Component.empty();
    private static String cacheKey;
    private static int page;
    private static int pageCount = 1;
    private static long lastBuildTime;

    private CurseRingTooltip() {
    }

    /**
     * 把当前页的正文追加到物品提示中。
     */
    public static void append(List<Component> tooltip) {
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        if (font == null || minecraft.player == null) return;

        long now = System.currentTimeMillis();
        if (now - lastBuildTime > HOVER_TIMEOUT_MS) page = 0;
        lastBuildTime = now;

        List<Component> lines = document(font);
        pageCount = Math.max(1, (lines.size() + VIEW_LINES - 1) / VIEW_LINES);
        page = Mth.clamp(page, 0, pageCount - 1);

        int start = page * VIEW_LINES;
        for (int i = 0; i < VIEW_LINES; i++) {
            int index = start + i;
            tooltip.add(index < lines.size() ? lines.get(index) : Component.empty());
        }
        tooltip.add(rule);
        tooltip.add(footer());
    }

    /**
     * 处理滚轮翻页。返回 true 表示本次滚动已被提示框消费，调用方应当取消原事件。
     */
    public static boolean scroll(double delta) {
        if (System.currentTimeMillis() - lastBuildTime > HOVER_TIMEOUT_MS) return false;
        int step = delta > 0 ? -1 : 1;
        page = Mth.clamp(page + step, 0, pageCount - 1);
        return true;
    }

    private static List<Component> document(Font font) {
        String key = cacheKey();
        if (key.equals(cacheKey)) return document;
        cacheKey = key;
        document = build(font);
        return document;
    }

    private static String cacheKey() {
        ModConfig config = ModConfigManager.getConfig();
        return Minecraft.getInstance().getLanguageManager().getSelected()
                + '|' + CurseAdvancementClient.triggeredVersion()
                + '|' + System.identityHashCode(config)
                + '|' + EnigmaticLegacyCompat.isLoaded()
                + '|' + (config != null && config.enableEnigmaticLegacyCompat);
    }

    private static List<Component> build(Font font) {
        List<Component> lines = new ArrayList<>();
        List<String> order = CurseAdvancementManager.curseOrder();

        wrap(lines, font, Component.translatable(KEY_PREFIX + "rule").getString(), ChatFormatting.DARK_GRAY, "");
        lines.add(Component.empty());

        List<Component> entries = new ArrayList<>();
        int triggered = 0;
        for (String curseId : order) {
            boolean active = CurseAdvancementClient.isTriggered(curseId);
            if (active) triggered++;

            String name = Component.translatable(ADVANCEMENT_PREFIX + curseId + ".title").getString();
            String text = Component.translatable(KEY_PREFIX + "entry", name, description(curseId)).getString();
            // 已经触发过的诅咒为红色，还没触发过的为灰色
            wrap(entries, font, text, active ? ChatFormatting.RED : ChatFormatting.DARK_GRAY, "");
        }

        String status = Component.translatable(KEY_PREFIX + "status", triggered, order.size()).getString();
        wrap(lines, font, status, ChatFormatting.WHITE, "");

        if (EnigmaticLegacyCompat.isEnabled()) {
            String compat = Component.translatable(KEY_PREFIX + "enigmatic",
                    EnigmaticLegacyCompat.enabledCurseCount()).getString();
            wrap(lines, font, compat, ChatFormatting.AQUA, "");
        }

        lines.add(Component.empty());
        lines.addAll(entries);

        rule = buildRule(font);
        return List.copyOf(lines);
    }

    private static String description(String curseId) {
        String text = Component.translatable(ADVANCEMENT_PREFIX + curseId + ".description").getString();
        String prefix = Component.translatable(KEY_PREFIX + "trigger_prefix").getString();
        if (!prefix.isEmpty() && text.startsWith(prefix)) {
            return text.substring(prefix.length()).strip();
        }
        return text;
    }

    private static Component buildRule(Font font) {
        int dashWidth = font.width("-");
        if (dashWidth <= 0) return Component.empty();
        // 比正文稍宽一点，保证每一页的提示框宽度都一致
        int count = Math.max(1, (MAX_WIDTH + 8) / dashWidth);
        return Component.literal("-".repeat(count)).withStyle(ChatFormatting.DARK_GRAY);
    }

    private static Component footer() {
        MutableComponent text = Component.translatable(KEY_PREFIX + "footer_page", page + 1, pageCount);
        if (pageCount > 1) {
            text.append(Component.literal("  ·  "))
                    .append(Component.translatable(KEY_PREFIX + "footer_scroll"));
        }
        return text.withStyle(ChatFormatting.DARK_GRAY);
    }

    private static void wrap(List<Component> out, Font font, String text, ChatFormatting color, String indent) {
        String raw = text.strip();
        if (raw.isEmpty()) return;

        int width = Math.max(32, MAX_WIDTH - font.width(indent));
        for (String line : split(font, raw, width)) {
            out.add(Component.literal(indent + line).withStyle(color));
        }
    }

    /**
     * 按像素宽度贪心换行：中文逐字断行，拉丁文按单词断行。
     */
    private static List<String> split(Font font, String text, int width) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (String token : tokenize(text)) {
            if (current.length() > 0 && font.width(current + token) > width) {
                lines.add(current.toString().stripTrailing());
                current.setLength(0);
                if (token.isBlank()) continue;
            }
            current.append(token);
        }

        String last = current.toString().stripTrailing();
        if (!last.isEmpty()) {
            lines.add(last);
        }
        return lines;
    }

    private static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        int index = 0;
        while (index < text.length()) {
            char c = text.charAt(index);
            if (Character.isWhitespace(c)) {
                tokens.add(" ");
                index++;
            } else if (isWide(c)) {
                tokens.add(String.valueOf(c));
                index++;
            } else {
                int start = index;
                while (index < text.length()) {
                    char next = text.charAt(index);
                    if (Character.isWhitespace(next) || isWide(next)) break;
                    index++;
                }
                tokens.add(text.substring(start, index));
            }
        }
        return tokens;
    }

    private static boolean isWide(char c) {
        return c >= 0x2E80;
    }
}

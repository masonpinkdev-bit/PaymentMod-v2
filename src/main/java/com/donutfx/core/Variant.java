package com.donutfx.core;

public enum Variant {
    GOLDEN_GOD("Golden God", 0xFFD447, 0xFFF3B0),
    VOID_COLLAPSE("Void Collapse", 0x7B2CFF, 0xE040FB),
    GALAXY("Galaxy", 0x4D7CFF, 0x9CF6FF),
    DIVINE("Divine", 0xFFF6D5, 0xFFD97A),
    MONEY_STORM("Money Storm", 0x3DDC68, 0xFFD447),
    DIMENSIONAL("Dimensional", 0x00E5FF, 0xFF3DCB),
    OVERLOAD("Overload", 0xFF3355, 0xFFFFFF),
    ROYAL("Royal", 0x9B4DFF, 0xFFC933),
    PHOENIX("Phoenix", 0xFF6A00, 0xFFE066),
    STORM_CROWN("Storm Crown", 0x66AAFF, 0xFFFFFF);

    public final String title;
    public final int primary, secondary;

    Variant(String title, int primary, int secondary) {
        this.title = title; this.primary = primary; this.secondary = secondary;
    }
    public String soundId() { return name().toLowerCase(java.util.Locale.ROOT); }
}

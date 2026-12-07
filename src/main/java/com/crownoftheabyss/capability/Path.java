package com.crownoftheabyss.capability;

public enum Path {
    NONE(0xFFFFFF), SOVEREIGN(0xD4AF37), VOIDWEAVER(0x7A2CFF), ARCHON(0xFFF8E0);
    public final int rgb;
    Path(int rgb) { this.rgb = rgb; }
}

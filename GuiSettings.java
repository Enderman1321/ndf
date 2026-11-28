package pl.visualsy.plus.core;

/** Settings for the ClickGUI itself (always "enabled"). */
public class GuiSettings extends Module {
    public final Setting font = mode("font", "GUI font", 0,
            "Default", "Uniform", "Alt (galactic)", "Illager", "Custom (resource pack)");
    public final ColorSet accent = color("accent", "Accent", 262);

    public GuiSettings() {
        super("gui", "GUI", "ClickGUI font and accent colour.", Category.SETTINGS);
        enabled = true;
    }
}

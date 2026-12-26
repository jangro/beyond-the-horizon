package bth.tweaks.compat.mapmarkers;

import dev.ftb.mods.ftbchunks.client.gui.LargeMapScreen;
import dev.ftb.mods.ftblibrary.icon.Color4I;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Button in the FTB Chunks large map's left column. Click: show hidden markers (dimmed) while the
 * map is open, so they can be brought back; a green bar under the icon says it is on. Shift+click:
 * hide every marker and waypoint, or show them again; the icon is faded while they are hidden.
 */
public final class HiddenMarkersButton extends Button {
    private static final Icon ICON = Icon.getIcon("moonlight:textures/map_marker/generic_structure.png");
    private static final Icon ICON_OFF = ICON.withColor(Color4I.rgba(255, 255, 255, 70));

    public HiddenMarkersButton(Panel panel) {
        super(panel, Component.m_237113_("Map markers"), ICON);
    }

    /** No button frame: just the icon, like the map's other buttons. */
    @Override
    public void drawBackground(GuiGraphics g, Theme theme, int x, int y, int w, int h) {
    }

    @Override
    public void drawIcon(GuiGraphics g, Theme theme, int x, int y, int w, int h) {
        (MarkerStore.hideAll() ? ICON_OFF : ICON).draw(g, x, y, w, h);
        if (MarkerStore.showHidden()) g.m_280509_(x + 2, y + h, x + w - 2, y + h + 1, 0xFF55FF55);
    }

    @Override
    public void addMouseOverText(TooltipList list) {
        list.string(MarkerStore.hideAll() ? "Map markers: \u00a77ALL HIDDEN" : "Map markers: \u00a7aSHOWN");
        list.string(MarkerStore.showHidden()
            ? "\u00a77Click: stop showing hidden markers"
            : "\u00a77Click: show hidden markers (dimmed) to bring them back");
        list.string(MarkerStore.hideAll()
            ? "\u00a77Shift+click: show the markers again"
            : "\u00a77Shift+click: hide all markers and waypoints");
    }

    @Override
    public void onClicked(MouseButton button) {
        if (Screen.m_96638_()) MarkerStore.toggleHideAll();
        else MarkerStore.setShowHidden(!MarkerStore.showHidden());
        LargeMapScreen.refreshIconsIfOpen();
        MapMarkersClient.refreshMinimap();
    }
}

package com.buuz135.industrial.gui.component;

import com.hrznstudio.titanium.client.screen.addon.WidgetScreenAddon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** The box for a number that several machines have. Apart from them, so that a server can load them without this class. */
public class NumberBoxScreenAddon extends WidgetScreenAddon {
    public NumberBoxScreenAddon(int x, int y, boolean negative, IntSupplier value, IntConsumer changed) {
        super(x, y, box(negative, value, changed));
    }

    private static EditBox box(boolean negative, IntSupplier value, IntConsumer changed) {
        EditBox edit = new EditBox(Minecraft.getInstance().font, 80, 26, 40, 12, Component.literal(value.getAsInt() + "")) {
            @Override
            public String getValue() {
                return value.getAsInt() + "";
            }
        };
        edit.setValue(value.getAsInt() + "");
        edit.setFilter(string -> string.isEmpty() || negative && string.equals("-") || number(string) != null);
        edit.setResponder(string -> {
            Integer number = number(string);
            if (number != null) changed.accept(number);
        });
        return edit;
    }

    private static Integer number(String string) {
        try {
            return Integer.decode(string);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

package industrialnexus.extremereactors.client;

import industrialnexus.storage.Nbt;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.Kind;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.Tier;
import industrialnexus.extremereactors.entity.Sensor;
import industrialnexus.extremereactors.net.PartMenu;
import industrialnexus.extremereactors.net.Payloads;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** The screen of every part. What it shows depends on the part; the values come from {@link PartMenu#state}. */
public class PartScreen extends AbstractContainerScreen<PartMenu> {
    private static final ResourceLocation ICONS = ExtremeReactors.id("textures/gui/multiblock/common_icons.png");
    private static final int TEXT = 0xff202020;
    private static final int GAUGE_TOP = 22;
    private static final String G = "gui.bigreactors.";
    private static final String R = "gui.bigreactors.rewrite.";

    /** Something drawn at a place, with a tooltip. */
    private record Widget(int x, int y, int width, int height, Painter painter, Supplier<List<Component>> tooltip) {
    }

    private interface Painter {
        void paint(GuiGraphics graphics, int x, int y);
    }

    private final ResourceLocation background;
    private final Kind kind;
    private final PartType type;
    private final List<Widget> widgets = new ArrayList<>();
    /** Brings buttons up to date with the state. */
    private final List<Runnable> updates = new ArrayList<>();
    private final List<EditBox> boxes = new ArrayList<>();
    private CompoundTag lastState;
    private int builtSensor = -2;
    private int builtBehavior = -2;

    public PartScreen(PartMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 224;
        imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
        kind = menu.missing() ? Kind.REACTOR : menu.entity.part.kind();
        type = menu.missing() ? PartType.CONTROLLER : menu.entity.type();
        background = ExtremeReactors.id("textures/gui/multiblock/" + (!menu.missing() && menu.entity.part.tier() == Tier.REINFORCED ? "reinforced" : "basic") + "_background.png");
        titleLabelX = 8;
        titleLabelY = 5;
    }

    private CompoundTag state() {
        return menu.state;
    }

    private void send(String action, int value) {
        send(action, value, "");
    }

    private void send(String action, int value, String text) {
        ClientPacketDistributor.sendToServer(new Payloads.Action(menu.containerId, action, value, text));
    }

    // --- building ---

    @Override
    protected void init() {
        super.init();
        widgets.clear();
        updates.clear();
        boxes.clear();
        lastState = null;
        if (menu.missing()) {
            return;
        }
        switch (type) {
            case CONTROLLER -> {
                switch (kind) {
                    case REACTOR -> reactor();
                    case TURBINE -> turbine();
                    case REPROCESSOR -> reprocessor();
                    case FLUIDIZER -> fluidizer();
                    case ENERGIZER -> energizer();
                }
            }
            case CONTROL_ROD -> controlRod();
            case SOLID_ACCESS_PORT -> accessPort("solidaccessport");
            case FLUID_ACCESS_PORT -> {
                accessPort("fluidaccessport");
                tank(12, "fuel_tank", G + "reactor.fluidaccessport.fueltank.tooltip.title", null);
                tank(38, "waste_tank", G + "reactor.fluidaccessport.wastetank.tooltip.title", null);
            }
            case FLUID_PORT, FLUID_PORT_ACTIVE, OUTPUT_PORT -> {
                if (menu.hasSlots()) {
                    return;
                }
                tank(12, "tank", R + "tank", null);
                if (type != PartType.OUTPUT_PORT) {
                    direction(G + "generator.fluidport.direction");
                }
            }
            case FLUID_INJECTOR -> {
                tank(12, "tank", R + "tank", null);
                button(110, 22, 104, Component.translatable(R + "void"), G + "reprocessor.controller.voidfluid.body", () -> send("void", 1));
            }
            case POWER_PORT, POWER_PORT_ACTIVE -> direction(G + "energizer.powerport.direction");
            case CHARGING_PORT -> button(84, 40, 56, Component.translatable(R + "eject"), G + "generator.chargingport.eject.tooltip.body", () -> send("eject", 1));
            case REDSTONE_PORT -> redstone();
            default -> {
            }
        }
    }

    private void reactor() {
        gauge(10, () -> fraction(Nbt.getIntOr(state(), "fuel", 0) + Nbt.getIntOr(state(), "waste", 0), Nbt.getIntOr(state(), "fuel_capacity", 0)), (graphics, x, y) -> {
            int capacity = Math.max(1, Nbt.getIntOr(state(), "fuel_capacity", 1));
            int waste = 64 * Nbt.getIntOr(state(), "waste", 0) / capacity, all = (int) (64L * (Nbt.getIntOr(state(), "fuel", 0) + Nbt.getIntOr(state(), "waste", 0)) / capacity);
            graphics.fill(x + 1, y + 65 - all, x + 17, y + 65 - waste, 0xff000000 | Nbt.getIntOr(state(), "fuel_color", 0));
            graphics.fill(x + 1, y + 65 - waste, x + 17, y + 65, 0xff000000 | Nbt.getIntOr(state(), "waste_color", 0));
        }, () -> lines(G + "reactor.controller.fuelbar.tooltip.title",
                value("fuel", mb(Nbt.getIntOr(state(), "fuel", 0))), value("waste", mb(Nbt.getIntOr(state(), "waste", 0))),
                value("capacity", mb(Nbt.getIntOr(state(), "fuel_capacity", 0))), value("rods", "" + Nbt.getIntOr(state(), "rods", 0)),
                value("richness", percent(fraction(Nbt.getIntOr(state(), "fuel", 0), Nbt.getIntOr(state(), "fuel", 0) + Nbt.getIntOr(state(), "waste", 0))))));
        heat(34, "fuel_heat", G + "reactor.controller.coreheatbar.tooltip");
        heat(58, "reactor_heat", G + "reactor.controller.casingheatbar.tooltip");
        energy(82, G + "reactor_turbine.controller.energybar.tooltip.body");
        // The two tanks only matter for actively cooled reactors, but showing them always keeps the screen steady.
        tank(106, "coolant", G + "reactor.controller.coolantbar.tooltip.title", G + "reactor.controller.coolantbar.tooltip.body");
        tank(130, "vapor", G + "reactor.controller.vaporbar.tooltip.title", G + "reactor.controller.vaporbar.tooltip.body");

        power(154, 22, 62, "reactor");
        toggle(154, 42, 62, "auto_eject", R + "auto_eject", G + "reactor.controller.wasteeject.tooltip.body");
        button(154, 62, 62, Component.translatable(R + "eject_waste"), G + "reactor.controller.wasteeject.tooltip.body", () -> send("eject_waste", 0));
        button(154, 82, 62, Component.translatable(R + "void"), G + "reactor.controller.voidreactants.tooltip.body", () -> send("void", 1));
        button(154, 102, 62, Component.literal("SCRAM").withStyle(ChatFormatting.RED), G + "reactor.controller.scram.tooltip.body", () -> send("scram", 1));

        text(10, 96, () -> Nbt.getBooleanOr(state(), "cooled", false)
                ? value("output_steam", mb(Nbt.getDoubleOr(state(), "generated", 0)) + "/t") : value("output", fe(Nbt.getDoubleOr(state(), "generated", 0)) + "/t"));
        text(10, 108, () -> value("fuel_used", String.format(Locale.ROOT, "%.3f mB/t", Nbt.getFloatOr(state(), "fuel_used", 0))));
        text(10, 120, () -> value("fertility", percent(Nbt.getFloatOr(state(), "fertility", 1))));
        text(10, 132, () -> value("core_heat", degrees("fuel_heat")));
        text(10, 144, () -> value("casing_heat", degrees("reactor_heat")));
    }

    private void turbine() {
        String c = G + "turbine.controller.";
        tank(10, "vapor", c + "vaporbar.title", c + "vaporbar.footer");
        tank(34, "coolant", c + "coolantbar.title", c + "coolantbar.footer");
        gauge(58, () -> fraction(Nbt.getFloatOr(state(), "rpm", 0), Nbt.getIntOr(state(), "max_rpm", 0)), bar(48, () -> fraction(Nbt.getFloatOr(state(), "rpm", 0), Nbt.getIntOr(state(), "max_rpm", 0))),
                () -> lines(c + "rpmbar.tooltip.title", Component.literal(rpm()), body(c + "rpmbar.tooltip.body")));
        energy(82, G + "reactor_turbine.controller.energybar.tooltip.body");

        power(110, 22, 106, "turbine");
        toggle(110, 42, 106, "coils", R + "coils", c + "inductor.tooltip.body");
        Button vent = button(110, 62, 106, Component.empty(), null, () -> send("vent", (Nbt.getIntOr(state(), "vent", 0) + 1) % 3));
        updates.add(() -> {
            String mode = new String[]{"overflow", "all", "donotvent"}[Nbt.getIntOr(state(), "vent", 0)];
            vent.setMessage(Component.translatable(R + "vent." + mode));
            vent.setTooltip(Tooltip.create(body(c + "vent." + mode + ".tooltip.body")));
        });
        text(110, 84, () -> Component.translatable(c + "flowrate.label"));
        number(110, 95, 60, "flow", 0);

        text(10, 96, () -> value("rotor", rpm()));
        text(10, 114, () -> value("output", fe(Nbt.getDoubleOr(state(), "generated", 0)) + "/t"));
        text(10, 126, () -> value("vapor_used", mb(Nbt.getIntOr(state(), "vapor_used", 0)) + "/t"));
        text(10, 138, () -> value("rotor_efficiency", percent(Nbt.getFloatOr(state(), "efficiency", 0))));
        text(10, 150, () -> value("blades", Nbt.getIntOr(state(), "blades", 0) + " (" + mb(Nbt.getIntOr(state(), "blade_capacity", 0)) + ")"));
    }

    private void reprocessor() {
        tank(10, "tank", G + "reprocessor.controller.coolantbar.title", null);
        energy(34, null);
        item(66, 46, "input");
        progress(90, 46);
        item(120, 46, "output");
        power(154, 22, 62, "reprocessor");
        button(154, 42, 62, Component.translatable(R + "void"), G + "reprocessor.controller.voidfluid.body", () -> send("void", 1));
        text(10, 96, () -> value("progress", percent(fraction(Nbt.getIntOr(state(), "progress", 0), Nbt.getIntOr(state(), "ticks", 1)))));
    }

    private void fluidizer() {
        energy(10, null);
        item(40, 32, "input0");
        item(40, 60, "input1");
        tank(40, "fluid0", R + "tank", null, () -> state().contains("fluid0"));
        tank(62, "fluid1", R + "tank", null, () -> state().contains("fluid1"));
        progress(88, 46);
        tank(120, "tank", G + "fluidizer.controller.fluidbar.title", null);
        power(154, 22, 62, "fluidizer");
        text(10, 96, () -> value("progress", percent(fraction(Nbt.getIntOr(state(), "progress", 0), Nbt.getIntOr(state(), "ticks", 1)))));
    }

    private void energizer() {
        energy(10, G + "energizer.controller.energybar.tooltip.body");
        power(154, 22, 62, "energizer");
        text(36, 26, () -> value("stored", fe(Nbt.getLongOr(state(), "energy", 0))));
        text(36, 38, () -> value("capacity", fe(Nbt.getLongOr(state(), "energy_capacity", 0))));
        text(36, 50, () -> value("in", fe(Nbt.getDoubleOr(state(), "in", 0)) + "/t"));
        text(36, 62, () -> value("out", fe(Nbt.getDoubleOr(state(), "out", 0)) + "/t"));
        text(36, 74, () -> value("cells", "" + Nbt.getIntOr(state(), "cells", 0)));
    }

    private void controlRod() {
        text(12, 28, () -> Component.translatable(G + "reactor.controlrod.name.label"));
        EditBox name = box(12, 40, 130, 32);
        updates.add(() -> fill(name, Nbt.getStringOr(state(), "name", "")));
        button(148, 39, 66, Component.translatable(G + "reactor.controlrod.name.set"), null, () -> send("name", 0, name.getValue()));
        text(12, 66, () -> Component.translatable(G + "reactor.controlrod.insertion.label"));
        EditBox insertion = box(12, 78, 50, 3);
        updates.add(() -> fill(insertion, "" + Nbt.getIntOr(state(), "insertion", 0)));
        for (int i = 0; i < 4; i++) {
            int change = new int[]{-10, -1, 1, 10}[i];
            button(66 + i * 26, 77, 25, Component.literal((change > 0 ? "+" : "") + change), null, () -> {
                int now = Math.clamp(parse(insertion) + change, 0, 100);
                insertion.setValue("" + now);
                send("insertion", now);
            });
        }
        button(12, 102, 98, Component.translatable(G + "reactor.controlrod.insertion.set"), null, () -> send("insertion", parse(insertion)));
        button(116, 102, 98, Component.translatable(G + "reactor.controlrod.insertion.setall"), null, () -> send("insertion_all", parse(insertion)));
        text(12, 128, () -> value("insertion", Nbt.getIntOr(state(), "insertion", 0) + "%"));
    }

    private void accessPort(String name) {
        String key = G + "reactor." + name + ".";
        int y = 22;
        if (menu.hasSlots()) {
            directionAt(8, y, 100, key + "direction");
            button(112, y, 52, Component.translatable(R + "eject_fuel"), key + "dumpfuel.tooltip.body", () -> send("eject_fuel", shift()));
            button(166, y, 52, Component.translatable(R + "eject_waste"), key + "dumpwaste.tooltip.body", () -> send("eject_waste", shift()));
        } else {
            directionAt(110, y, 104, key + "direction");
            button(110, 42, 104, Component.translatable(R + "eject_fuel"), key + "dumpfuel.tooltip.body", () -> send("eject_fuel", shift()));
            button(110, 62, 104, Component.translatable(R + "eject_waste"), key + "dumpwaste.tooltip.body", () -> send("eject_waste", shift()));
        }
    }

    private int shift() {
        return net.minecraft.client.gui.screens.Screen.hasShiftDown() ? 1 : 0;
    }

    private void redstone() {
        List<Sensor> sensors = Sensor.of(kind);
        int at = Nbt.getIntOr(state(), "sensor", -1), mode = Nbt.getIntOr(state(), "behavior", -1);
        builtSensor = at;
        builtBehavior = mode;
        Sensor sensor = at < 0 ? null : Sensor.values()[at];
        int position = sensors.indexOf(sensor);
        int count = sensors.size() + 1;
        java.util.function.IntConsumer choose = step -> {
            int next = Math.floorMod(position + 1 + step, count) - 1;
            send("sensor", next < 0 ? -1 : sensors.get(next).ordinal());
        };
        button(10, 24, 20, Component.literal("<"), null, () -> choose.accept(-1));
        button(194, 24, 20, Component.literal(">"), null, () -> choose.accept(1));
        Component name = sensor == null ? Component.translatable(R + "no_sensor") : Component.translatable(sensor.key() + ".title");
        centered(112, 30, () -> name);
        if (sensor == null) {
            return;
        }
        Component body = body(sensor.key() + ".body");
        widgets.add(new Widget(32, 24, 160, 18, (graphics, x, y) -> { }, () -> List.of(name, body)));
        Sensor.Behavior behavior = mode < 0 ? sensor.behaviors.getFirst() : Sensor.Behavior.values()[mode];
        centered(112, 56, () -> Component.translatable(behavior.key()));
        if (sensor.behaviors.size() > 1) {
            int index = sensor.behaviors.indexOf(behavior), size = sensor.behaviors.size();
            button(10, 50, 20, Component.literal("<"), null, () -> send("behavior", sensor.behaviors.get(Math.floorMod(index - 1, size)).ordinal()));
            button(194, 50, 20, Component.literal(">"), null, () -> send("behavior", sensor.behaviors.get((index + 1) % size).ordinal()));
        }
        int numbers = sensor.numbers(behavior);
        String unit = switch (sensor) {
            case REACTOR_CONTROL_ROD, REACTOR_RICHNESS, REACTOR_ENERGY, TURBINE_ENERGY -> "%";
            case REACTOR_FUEL_HEAT, REACTOR_CASING_HEAT -> "°C";
            case TURBINE_RPM -> "RPM";
            default -> "mB";
        };
        String[] labels = numbers == 2 ? behavior == Sensor.Behavior.SET_FROM_SIGNAL ? new String[]{"with_signal", "without_signal"} : new String[]{"min", "max"}
                : new String[]{"value"};
        for (int i = 0; i < numbers; i++) {
            int y = 78 + i * 26;
            String label = labels[i];
            text(12, y + 5, () -> Component.translatable(R + label).append(" " + unit));
            number(104, y, 66, "value" + (i + 1), 0);
        }
    }

    // --- pieces ---

    private void direction(String key) {
        directionAt(110, 22, 104, key);
    }

    private void directionAt(int x, int y, int width, String key) {
        Button button = button(x, y, width, Component.empty(), null, () -> send("output", Nbt.getBooleanOr(state(), "output", false) ? 0 : 1));
        updates.add(() -> {
            String mode = Nbt.getBooleanOr(state(), "output", false) ? "output" : "input";
            button.setMessage(Component.translatable(key + mode + ".tooltip.title"));
            button.setTooltip(Tooltip.create(body(key + mode + ".tooltip.body")));
        });
    }

    private void power(int x, int y, int width, String machine) {
        Button button = button(x, y, width, Component.empty(), null, () -> send("active", Nbt.getBooleanOr(state(), "active", false) ? 0 : 1));
        updates.add(() -> {
            boolean on = Nbt.getBooleanOr(state(), "active", false);
            button.setMessage(Component.translatable(R + (on ? "on" : "off")).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            button.setTooltip(Tooltip.create(Component.translatable(G + machine + ".controller." + (on ? "off" : "on") + ".title")));
        });
    }

    private void toggle(int x, int y, int width, String key, String label, String tooltip) {
        Button button = button(x, y, width, Component.empty(), tooltip, () -> send(key, Nbt.getBooleanOr(state(), key, false) ? 0 : 1));
        updates.add(() -> button.setMessage(Component.translatable(label + (Nbt.getBooleanOr(state(), key, false) ? ".on" : ".off"))));
    }

    private Button button(int x, int y, int width, Component label, String tooltip, Runnable press) {
        Button.Builder builder = Button.builder(label, b -> press.run()).bounds(leftPos + x, topPos + y, width, 18);
        if (tooltip != null) {
            builder.tooltip(Tooltip.create(body(tooltip)));
        }
        return addRenderableWidget(builder.build());
    }

    private EditBox box(int x, int y, int width, int length) {
        EditBox box = new EditBox(font, leftPos + x, topPos + y, width, 16, Component.empty());
        box.setMaxLength(length);
        boxes.add(box);
        return addRenderableWidget(box);
    }

    /** A number with a button to set it. */
    private void number(int x, int y, int width, String key, int min) {
        EditBox box = box(x, y + 1, width, 9);
        box.setFilter(text -> text.chars().allMatch(Character::isDigit));
        updates.add(() -> fill(box, "" + Nbt.getIntOr(state(), key, min)));
        button(x + width + 4, y, 40, Component.translatable(R + "set"), null, () -> send(key, parse(box)));
    }

    private static int parse(EditBox box) {
        try {
            return Integer.parseInt(box.getValue());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Shows the value of the server unless the player is typing. */
    private void fill(EditBox box, String value) {
        if (!box.isFocused() && !box.getValue().equals(value)) {
            box.setValue(value);
        }
    }

    private void text(int x, int y, Supplier<Component> text) {
        widgets.add(new Widget(x, y, 0, 0, (graphics, px, py) -> graphics.drawString(font, text.get(), px, py, TEXT, false), List::of));
    }

    private void centered(int x, int y, Supplier<Component> text) {
        widgets.add(new Widget(x, y, 0, 0, (graphics, px, py) -> {
            Component line = text.get();
            graphics.drawString(font, line, px - font.width(line) / 2, py, TEXT, false);
        }, List::of));
    }

    private void item(int x, int y, String key) {
        Supplier<ItemStack> stack = () -> industrialnexus.storage.Nbt.getString(state(), key).map(id -> new ItemStack(BuiltInRegistries.ITEM.getValue(ResourceLocation.parse(id)),
                Nbt.getIntOr(state(), key + "_count", 1))).orElse(ItemStack.EMPTY);
        widgets.add(new Widget(x, y, 16, 16, (graphics, px, py) -> {
            if (state().contains(key)) {
                slot(graphics, px, py);
                graphics.renderItem(stack.get(), px, py);
                graphics.renderItemDecorations(font, stack.get(), px, py);
            }
        }, () -> stack.get().isEmpty() ? List.of() : List.of(stack.get().getHoverName())));
    }

    private void progress(int x, int y) {
        widgets.add(new Widget(x, y, 24, 16, (graphics, px, py) -> {
            int done = (int) (24 * fraction(Nbt.getIntOr(state(), "progress", 0), Nbt.getIntOr(state(), "ticks", 1)));
            graphics.fill(px, py + 6, px + 24, py + 10, 0xff555555);
            graphics.fill(px, py + 6, px + done, py + 10, 0xff40c040);
        }, () -> List.of(value("progress", percent(fraction(Nbt.getIntOr(state(), "progress", 0), Nbt.getIntOr(state(), "ticks", 1)))))));
    }

    private void gauge(int x, java.util.function.DoubleSupplier fill, Painter painter, Supplier<List<Component>> tooltip) {
        widgets.add(new Widget(x, GAUGE_TOP, 18, 66, (graphics, px, py) -> {
            graphics.blit(RenderType::guiTextured, ICONS, px, py, 174, 126, 18, 66, 192, 192);
            painter.paint(graphics, px, py);
        }, tooltip));
    }

    /** One of the coloured bars of the icon sheet, filled from below. */
    private Painter bar(int u, java.util.function.DoubleSupplier fill) {
        return (graphics, x, y) -> {
            int height = (int) Math.round(64 * Math.clamp(fill.getAsDouble(), 0, 1));
            graphics.blit(RenderType::guiTextured, ICONS, x + 1, y + 65 - height, u, 112 + 64 - height, 16, height, 192, 192);
        };
    }

    private void heat(int x, String key, String tooltip) {
        java.util.function.DoubleSupplier fill = () -> Nbt.getDoubleOr(state(), key, 0) / 2000;
        gauge(x, fill, bar(16, fill), () -> lines(tooltip + ".title", Component.literal(degrees(key)), body(tooltip + ".body")));
    }

    private void energy(int x, String tooltip) {
        java.util.function.DoubleSupplier fill = () -> fraction(Nbt.getLongOr(state(), "energy", 0), Nbt.getLongOr(state(), "energy_capacity", 0));
        gauge(x, fill, bar(0, fill), () -> {
            List<Component> lines = lines(R + "energy", Component.literal(fe(Nbt.getLongOr(state(), "energy", 0)) + " / " + fe(Nbt.getLongOr(state(), "energy_capacity", 0))),
                    Component.literal(percent(fill.getAsDouble())));
            if (tooltip != null) {
                lines.add(body(tooltip));
            }
            return lines;
        });
    }

    private void tank(int x, String key, String title, String tooltip) {
        tank(x, key, title, tooltip, () -> true);
    }

    private void tank(int x, String key, String title, String tooltip, BooleanSupplier visible) {
        Supplier<CompoundTag> tank = () -> industrialnexus.storage.Nbt.getCompound(state(), key).orElseGet(CompoundTag::new);
        widgets.add(new Widget(x, GAUGE_TOP, 18, 66, (graphics, px, py) -> {
            if (!visible.getAsBoolean()) {
                return;
            }
            graphics.blit(RenderType::guiTextured, ICONS, px, py, 174, 126, 18, 66, 192, 192);
            int height = (int) Math.ceil(64 * fraction(Nbt.getIntOr(tank.get(), "amount", 0), Nbt.getIntOr(tank.get(), "capacity", 0)));
            industrialnexus.storage.Nbt.getString(tank.get(), "fluid").ifPresent(id -> fluid(graphics, px + 1, py + 65 - height, height, BuiltInRegistries.FLUID.getValue(ResourceLocation.parse(id))));
        }, () -> {
            if (!visible.getAsBoolean()) {
                return List.of();
            }
            List<Component> lines = lines(title);
            industrialnexus.storage.Nbt.getString(tank.get(), "fluid").ifPresent(id -> lines.add(new FluidStack(BuiltInRegistries.FLUID.getValue(ResourceLocation.parse(id)), 1).getHoverName()));
            lines.add(Component.literal(mb(Nbt.getIntOr(tank.get(), "amount", 0)) + " / " + mb(Nbt.getIntOr(tank.get(), "capacity", 0))));
            if (tooltip != null) {
                lines.add(body(tooltip));
            }
            return lines;
        }));
    }

    private void fluid(GuiGraphics graphics, int x, int y, int height, Fluid fluid) {
        FluidStack stack = new FluidStack(fluid, 1);
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid);
        var sprite = minecraft.getModelManager().getAtlas(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS).getSprite(extensions.getStillTexture(stack));
        int color = extensions.getTintColor(stack);
        graphics.enableScissor(x, y, x + 16, y + height);
        for (int bottom = y + height; bottom > y; bottom -= 16) {
            graphics.blitSprite(RenderType::guiTextured, sprite, x, bottom - 16, 16, 16, color);
        }
        graphics.disableScissor();
    }

    // --- words ---

    static double fraction(double amount, double capacity) {
        return capacity <= 0 ? 0 : Math.clamp(amount / capacity, 0, 1);
    }

    private static List<Component> lines(String title, Component... more) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(title).withStyle(ChatFormatting.GOLD));
        lines.addAll(List.of(more));
        return lines;
    }

    private static Component value(String key, String value) {
        return Component.translatable(R + key, value);
    }

    private static Component body(String key) {
        return Component.translatable(key).withStyle(ChatFormatting.GRAY);
    }

    static String percent(double fraction) {
        return String.format(Locale.ROOT, "%.0f%%", fraction * 100);
    }

    private String degrees(String key) {
        return String.format(Locale.ROOT, "%.0f °C", Nbt.getDoubleOr(state(), key, 0));
    }

    private String rpm() {
        return String.format(Locale.ROOT, "%.0f RPM", Nbt.getFloatOr(state(), "rpm", 0));
    }

    static String fe(double amount) {
        return number(amount) + "FE";
    }

    private static String mb(double amount) {
        return amount < 10_000 ? String.format(Locale.ROOT, "%.0f mB", amount) : number(amount / 1000) + "B";
    }

    private static String number(double amount) {
        String[] units = {"", "k", "M", "G", "T", "P", "E"};
        int unit = 0;
        while (Math.abs(amount) >= 1000 && unit < units.length - 1) {
            amount /= 1000;
            unit++;
        }
        return String.format(Locale.ROOT, unit == 0 ? "%.0f %s" : "%.2f %s", amount, units[unit]);
    }

    // --- drawing ---

    @Override
    protected void containerTick() {
        super.containerTick();
        if (menu.missing()) {
            onClose();
            return;
        }
        if (menu.state != lastState) {
            if (type == PartType.REDSTONE_PORT && (builtSensor != Nbt.getIntOr(state(), "sensor", -1) || builtBehavior != Nbt.getIntOr(state(), "behavior", -1))) {
                rebuildWidgets();
            }
            lastState = menu.state;
            updates.forEach(Runnable::run);
        }
    }

    private static void slot(GuiGraphics graphics, int x, int y) {
        graphics.fill(x - 1, y - 1, x + 17, y + 17, 0xff373737);
        graphics.fill(x, y, x + 17, y + 17, 0xffffffff);
        graphics.fill(x, y, x + 16, y + 16, 0xff8b8b8b);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        super.renderBackground(graphics, mouseX, mouseY, partial);
        graphics.blit(RenderType::guiTextured, background, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        menu.slots.forEach(slot -> slot(graphics, leftPos + slot.x, topPos + slot.y));
        for (Widget widget : widgets) {
            widget.painter.paint(graphics, leftPos + widget.x, topPos + widget.y);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, TEXT, false);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        for (Widget widget : widgets) {
            if (widget.width > 0 && isHovering(widget.x, widget.y, widget.width, widget.height, mouseX, mouseY)) {
                List<Component> lines = widget.tooltip.get();
                if (!lines.isEmpty()) {
                    graphics.renderTooltip(font, lines.stream().flatMap(line -> font.split(line, 200).stream()).toList(), mouseX, mouseY);
                }
            }
        }
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        for (EditBox box : boxes) {
            // Letters typed into a box must not close the screen.
            if (box.isFocused() && !(key == 256)) {
                return box.keyPressed(key, scanCode, modifiers) || box.canConsumeInput() || super.keyPressed(key, scanCode, modifiers);
            }
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    // Minecraft 1.21.11 has a separate method for the background and does not draw the slot tooltip by itself.
    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        renderTooltip(graphics, mouseX, mouseY);
    }
}

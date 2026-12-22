package industrialnexus.extremereactors;

/** What a part of a multiblock machine does. */
public enum PartType {
    CASING(Place.ANYWHERE_OUTSIDE),
    GLASS(Place.FACE),
    CONTROLLER(Place.FACE),
    POWER_PORT(Place.FACE),
    POWER_PORT_ACTIVE(Place.FACE),
    CHARGING_PORT(Place.FACE),
    REDSTONE_PORT(Place.FACE),
    FLUID_PORT(Place.FACE),
    FLUID_PORT_ACTIVE(Place.FACE),
    CREATIVE_SOURCE(Place.FACE),
    COMPUTER_PORT(Place.FACE),
    MEKANISM_PORT(Place.FACE),
    // reactor
    CONTROL_ROD(Place.FACE),
    SOLID_ACCESS_PORT(Place.FACE),
    FLUID_ACCESS_PORT(Place.FACE),
    FUEL_ROD(Place.INSIDE),
    // turbine
    BEARING(Place.FACE),
    SHAFT(Place.INSIDE),
    BLADE(Place.INSIDE),
    // reprocessor and fluidizer
    SOLID_INJECTOR(Place.FACE),
    FLUID_INJECTOR(Place.FACE),
    OUTPUT_PORT(Place.FACE),
    COLLECTOR(Place.FACE),
    // energizer
    CELL(Place.INSIDE),
    STATUS(Place.FACE);

    public enum Place { ANYWHERE_OUTSIDE, FACE, INSIDE }

    public final Place place;

    PartType(Place place) {
        this.place = place;
    }
}

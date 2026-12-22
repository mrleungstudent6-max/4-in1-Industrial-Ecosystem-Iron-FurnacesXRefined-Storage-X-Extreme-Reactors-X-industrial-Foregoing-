package industrialnexus.extremereactors;

/** The two grades of reactor and turbine parts, with the values of the original mod. Other machines use {@link #NONE}. */
public enum Tier {
    NONE("", 0, 0, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0),
    BASIC("basic_", 5, 10, 0.8, 10_000, 50_000, 250, 10_000, 500, 1000, 15, 1000, 8, 250),
    REINFORCED("reinforced_", Integer.MAX_VALUE, Integer.MAX_VALUE, 1, 30_000, 50_000_000, 25_000, 20_000, 25_000, 2000, 25, 2000, 10, 500);

    public final String prefix;
    /** Side limit on top of the one in the config. */
    public final int maxSide;
    public final int maxTurbineHeight;
    public final double efficiency;
    public final int reactorEnergyPerPart;
    /** FE per tick and power port. */
    public final int maxExtract;
    public final int reactorCharge;
    public final int turbineEnergyPerPart;
    public final int turbineCharge;
    /** mB per tick. */
    public final int maxFlow;
    public final int fluidPerBlade;
    public final int maxRpm;
    public final int rotorPartMass;
    public final int turbineFluidPerPart;

    Tier(String prefix, int maxSide, int maxTurbineHeight, double efficiency, int reactorEnergyPerPart, int maxExtract,
         int reactorCharge, int turbineEnergyPerPart, int turbineCharge, int maxFlow, int fluidPerBlade, int maxRpm,
         int rotorPartMass, int turbineFluidPerPart) {
        this.prefix = prefix;
        this.maxSide = maxSide;
        this.maxTurbineHeight = maxTurbineHeight;
        this.efficiency = efficiency;
        this.reactorEnergyPerPart = reactorEnergyPerPart;
        this.maxExtract = maxExtract;
        this.reactorCharge = reactorCharge;
        this.turbineEnergyPerPart = turbineEnergyPerPart;
        this.turbineCharge = turbineCharge;
        this.maxFlow = maxFlow;
        this.fluidPerBlade = fluidPerBlade;
        this.maxRpm = maxRpm;
        this.rotorPartMass = rotorPartMass;
        this.turbineFluidPerPart = turbineFluidPerPart;
    }

    public int turbineMaxFluid() {
        return this == BASIC ? 10_000 : 300_000;
    }
}

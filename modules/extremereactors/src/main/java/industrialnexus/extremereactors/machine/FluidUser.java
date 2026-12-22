package industrialnexus.extremereactors.machine;

/** A machine whose fluid ports lead to one tank for what comes in and one for what goes out. */
public interface FluidUser {
    Tank fluidIn();

    Tank fluidOut();
}

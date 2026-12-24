package industrialnexus.older;

/** To the right of the mouse if there is room, and always on the screen. */
public final class DefaultTooltipPositioner implements ClientTooltipPositioner {
    public static final ClientTooltipPositioner INSTANCE = new DefaultTooltipPositioner();

    private DefaultTooltipPositioner() {}

    @Override
    public Vector2i positionTooltip(int screenWidth, int screenHeight, int x, int y, int width, int height) {
        int left = x + 12, top = y - 12;
        if (left + width > screenWidth) left = Math.max(left - 24 - width, 4);
        if (top + height + 3 > screenHeight) top = screenHeight - height - 3;
        return new Vector2i(left, top);
    }
}

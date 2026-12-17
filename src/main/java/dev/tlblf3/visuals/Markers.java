package dev.tlblf3.visuals;

import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public final class Markers {
    public record Marker(String name, Vec3d pos, long createdMs) {}

    public static final List<Marker> LIST = new ArrayList<>();
    private static int counter = 1;

    public static void add(Vec3d pos) {
        LIST.add(new Marker("Метка " + counter++, pos, System.currentTimeMillis()));
    }

    public static void clear() {
        LIST.clear();
        counter = 1;
    }
}

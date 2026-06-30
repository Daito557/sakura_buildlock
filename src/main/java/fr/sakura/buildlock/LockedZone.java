package fr.sakura.buildlock;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class LockedZone {
    public final String name;
    public final String owner;
    public final ResourceKey<Level> dimension;
    private final BlockPos min;
    private final BlockPos max;

    public LockedZone(String name, String owner, ResourceKey<Level> dimension, BlockPos a, BlockPos b) {
        this.name = name;
        this.owner = owner;
        this.dimension = dimension;
        this.min = new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
        this.max = new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
    }

    public boolean contains(ResourceKey<Level> dim, BlockPos pos) {
        if (!dim.equals(this.dimension)) return false;
        return pos.getX() >= min.getX() && pos.getX() <= max.getX()
            && pos.getY() >= min.getY() && pos.getY() <= max.getY()
            && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
    }

    public int volume() {
        return (max.getX() - min.getX() + 1) * (max.getY() - min.getY() + 1) * (max.getZ() - min.getZ() + 1);
    }

    public BlockPos getMin() { return min; }
    public BlockPos getMax() { return max; }

    public String serialize() {
        return name + ";" + owner + ";" + dimension.location() + ";"
            + min.getX() + "," + min.getY() + "," + min.getZ() + ";"
            + max.getX() + "," + max.getY() + "," + max.getZ();
    }

    public static LockedZone deserialize(String line) {
        String[] parts = line.split(";");
        String name = parts[0];
        String owner = parts[1];
        ResourceKey<Level> dim = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
            net.minecraft.resources.ResourceLocation.parse(parts[2]));
        int[] mn = parseCoords(parts[3]);
        int[] mx = parseCoords(parts[4]);
        BlockPos a = new BlockPos(mn[0], mn[1], mn[2]);
        BlockPos b = new BlockPos(mx[0], mx[1], mx[2]);
        return new LockedZone(name, owner, dim, a, b);
    }

    private static int[] parseCoords(String s) {
        String[] c = s.split(",");
        return new int[]{Integer.parseInt(c[0]), Integer.parseInt(c[1]), Integer.parseInt(c[2])};
    }
}

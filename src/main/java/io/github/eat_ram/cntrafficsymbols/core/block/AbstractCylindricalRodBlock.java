package io.github.eat_ram.cntrafficsymbols.core.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;
import org.jetbrains.annotations.NotNull;

import static net.minecraft.util.shape.VoxelShapes.cuboid;
import static net.minecraft.util.shape.VoxelShapes.empty;
import static net.minecraft.util.shape.VoxelShapes.union;

public abstract class AbstractCylindricalRodBlock extends Block {
    private static final byte @NotNull[]@NotNull[] HALF_WIDTHS = {
        {6, 16}, {8, 15}, {10, 14}, {11, 13}, {12, 12},
        {13, 11}, {14, 10}, {15, 8}, {16, 6}
    };

    public static VoxelShape createCollisionShape(
        Direction.@NotNull Axis axis, double bx, double by, double bz,
        double height
    ) {
        VoxelShape shape = empty();
        double start;
        double cu;
        double cv;
        switch (axis) {
            case X:  start = bx; cu = by; cv = bz; break;
            case Z:  start = bz; cu = bx; cv = by; break;
            default: start = by; cu = bx; cv = bz;
        }
        double end = start + height;
        for (byte[] hw : HALF_WIDTHS) {
            double du = hw[0] / 128.;
            double dv = hw[1] / 128.;
            shape = union(shape, switch (axis) {
                case X ->
                cuboid(start, cu - du, cv - dv, end, cu + du, cv + dv);
                case Z ->
                cuboid(cu - du, cv - dv, start, cu + du, cv + dv, end);
                default ->
                cuboid(cu - du, start, cv - dv, cu + du, end, cv + dv);
            });
        }
        return shape;
    }

    public static VoxelShape createOutlineShape(
        Direction.@NotNull Axis axis, double bx, double by, double bz,
        double height
    ) {
        double start;
        double cu;
        double cv;
        switch (axis) {
            case X:  start = bx; cu = by; cv = bz; break;
            case Z:  start = bz; cu = bx; cv = by; break;
            default: start = by; cu = bx; cv = bz;
        }
        double end = start + height;
        double r = 0.125;
        return switch (axis) {
            case X -> cuboid(start, cu - r, cv - r, end, cu + r, cv + r);
            case Z -> cuboid(cu - r, cv - r, start, cu + r, cv + r, end);
            default -> cuboid(cu - r, start, cv - r, cu + r, end, cv + r);
        };
    }

    public static final VoxelShape DOWN_CENTER =
    createCollisionShape(Direction.Axis.Y, 0.5, 0., 0.5, 0.5);
    public static final VoxelShape OUTLINE_DOWN_CENTER =
    createOutlineShape(Direction.Axis.Y, 0.5, 0., 0.5, 0.5);
    public static final VoxelShape DOWN_NORTH =
    createCollisionShape(Direction.Axis.Y, 0.5, 0., 0.125, 0.5);
    public static final VoxelShape OUTLINE_DOWN_NORTH =
    createOutlineShape(Direction.Axis.Y, 0.5, 0., 0.125, 0.5);
    public static final VoxelShape DOWN_NORTHEAST =
    createCollisionShape(Direction.Axis.Y, 0.875, 0., 0.125, 0.5);
    public static final VoxelShape OUTLINE_DOWN_NORTHEAST =
    createOutlineShape(Direction.Axis.Y, 0.875, 0., 0.125, 0.5);
    public static final VoxelShape DOWN_EAST =
    createCollisionShape(Direction.Axis.Y, 0.875, 0., 0.5, 0.5);
    public static final VoxelShape OUTLINE_DOWN_EAST =
    createOutlineShape(Direction.Axis.Y, 0.875, 0., 0.5, 0.5);
    public static final VoxelShape DOWN_SOUTHEAST =
    createCollisionShape(Direction.Axis.Y, 0.875, 0., 0.875, 0.5);
    public static final VoxelShape OUTLINE_DOWN_SOUTHEAST =
    createOutlineShape(Direction.Axis.Y, 0.875, 0., 0.875, 0.5);
    public static final VoxelShape DOWN_SOUTH =
    createCollisionShape(Direction.Axis.Y, 0.5, 0., 0.875, 0.5);
    public static final VoxelShape OUTLINE_DOWN_SOUTH =
    createOutlineShape(Direction.Axis.Y, 0.5, 0., 0.875, 0.5);
    public static final VoxelShape DOWN_SOUTHWEST =
    createCollisionShape(Direction.Axis.Y, 0.125, 0., 0.875, 0.5);
    public static final VoxelShape OUTLINE_DOWN_SOUTHWEST =
    createOutlineShape(Direction.Axis.Y, 0.125, 0., 0.875, 0.5);
    public static final VoxelShape DOWN_WEST =
    createCollisionShape(Direction.Axis.Y, 0.125, 0., 0.5, 0.5);
    public static final VoxelShape OUTLINE_DOWN_WEST =
    createOutlineShape(Direction.Axis.Y, 0.125, 0., 0.5, 0.5);
    public static final VoxelShape DOWN_NORTHWEST =
    createCollisionShape(Direction.Axis.Y, 0.125, 0., 0.125, 0.5);
    public static final VoxelShape OUTLINE_DOWN_NORTHWEST =
    createOutlineShape(Direction.Axis.Y, 0.125, 0., 0.125, 0.5);
    public static final VoxelShape UP_CENTER =
    createCollisionShape(Direction.Axis.Y, 0.5, 0.5, 0.5, 0.5);
    public static final VoxelShape OUTLINE_UP_CENTER =
    createOutlineShape(Direction.Axis.Y, 0.5, 0.5, 0.5, 0.5);
    public static final VoxelShape UP_NORTH =
    createCollisionShape(Direction.Axis.Y, 0.5, 0.5, 0.125, 0.5);
    public static final VoxelShape OUTLINE_UP_NORTH =
    createOutlineShape(Direction.Axis.Y, 0.5, 0.5, 0.125, 0.5);
    public static final VoxelShape UP_NORTHEAST =
    createCollisionShape(Direction.Axis.Y, 0.875, 0.5, 0.125, 0.5);
    public static final VoxelShape OUTLINE_UP_NORTHEAST =
    createOutlineShape(Direction.Axis.Y, 0.875, 0.5, 0.125, 0.5);
    public static final VoxelShape UP_EAST =
    createCollisionShape(Direction.Axis.Y, 0.875, 0.5, 0.5, 0.5);
    public static final VoxelShape OUTLINE_UP_EAST =
    createOutlineShape(Direction.Axis.Y, 0.875, 0.5, 0.5, 0.5);
    public static final VoxelShape UP_SOUTHEAST =
    createCollisionShape(Direction.Axis.Y, 0.875, 0.5, 0.875, 0.5);
    public static final VoxelShape OUTLINE_UP_SOUTHEAST =
    createOutlineShape(Direction.Axis.Y, 0.875, 0.5, 0.875, 0.5);
    public static final VoxelShape UP_SOUTH =
    createCollisionShape(Direction.Axis.Y, 0.5, 0.5, 0.875, 0.5);
    public static final VoxelShape OUTLINE_UP_SOUTH =
    createOutlineShape(Direction.Axis.Y, 0.5, 0.5, 0.875, 0.5);
    public static final VoxelShape UP_SOUTHWEST =
    createCollisionShape(Direction.Axis.Y, 0.125, 0.5, 0.875, 0.5);
    public static final VoxelShape OUTLINE_UP_SOUTHWEST =
    createOutlineShape(Direction.Axis.Y, 0.125, 0.5, 0.875, 0.5);
    public static final VoxelShape UP_WEST =
    createCollisionShape(Direction.Axis.Y, 0.125, 0.5, 0.5, 0.5);
    public static final VoxelShape OUTLINE_UP_WEST =
    createOutlineShape(Direction.Axis.Y, 0.125, 0.5, 0.5, 0.5);
    public static final VoxelShape UP_NORTHWEST =
    createCollisionShape(Direction.Axis.Y, 0.125, 0.5, 0.125, 0.5);
    public static final VoxelShape OUTLINE_UP_NORTHWEST =
    createOutlineShape(Direction.Axis.Y, 0.125, 0.5, 0.125, 0.5);
    public static final VoxelShape NORTH_CENTER =
    createCollisionShape(Direction.Axis.Z, 0.5, 0.5, 0., 0.5);
    public static final VoxelShape OUTLINE_NORTH_CENTER =
    createOutlineShape(Direction.Axis.Z, 0.5, 0.5, 0., 0.5);
    public static final VoxelShape NORTH_UPPER =
    createCollisionShape(Direction.Axis.Z, 0.5, 0.875, 0., 0.5);
    public static final VoxelShape OUTLINE_NORTH_UPPER =
    createOutlineShape(Direction.Axis.Z, 0.5, 0.875, 0., 0.5);
    public static final VoxelShape NORTH_UPPEREAST =
    createCollisionShape(Direction.Axis.Z, 0.875, 0.875, 0., 0.5);
    public static final VoxelShape OUTLINE_NORTH_UPPEREAST =
    createOutlineShape(Direction.Axis.Z, 0.875, 0.875, 0., 0.5);
    public static final VoxelShape NORTH_EAST =
    createCollisionShape(Direction.Axis.Z, 0.875, 0.5, 0., 0.5);
    public static final VoxelShape OUTLINE_NORTH_EAST =
    createOutlineShape(Direction.Axis.Z, 0.875, 0.5, 0., 0.5);
    public static final VoxelShape NORTH_LOWEREAST =
    createCollisionShape(Direction.Axis.Z, 0.875, 0.125, 0., 0.5);
    public static final VoxelShape OUTLINE_NORTH_LOWEREAST =
    createOutlineShape(Direction.Axis.Z, 0.875, 0.125, 0., 0.5);
    public static final VoxelShape NORTH_LOWER =
    createCollisionShape(Direction.Axis.Z, 0.5, 0.125, 0., 0.5);
    public static final VoxelShape OUTLINE_NORTH_LOWER =
    createOutlineShape(Direction.Axis.Z, 0.5, 0.125, 0., 0.5);
    public static final VoxelShape NORTH_LOWERWEST =
    createCollisionShape(Direction.Axis.Z, 0.125, 0.125, 0., 0.5);
    public static final VoxelShape OUTLINE_NORTH_LOWERWEST =
    createOutlineShape(Direction.Axis.Z, 0.125, 0.125, 0., 0.5);
    public static final VoxelShape NORTH_WEST =
    createCollisionShape(Direction.Axis.Z, 0.125, 0.5, 0., 0.5);
    public static final VoxelShape OUTLINE_NORTH_WEST =
    createOutlineShape(Direction.Axis.Z, 0.125, 0.5, 0., 0.5);
    public static final VoxelShape NORTH_UPPERWEST =
    createCollisionShape(Direction.Axis.Z, 0.125, 0.875, 0., 0.5);
    public static final VoxelShape OUTLINE_NORTH_UPPERWEST =
    createOutlineShape(Direction.Axis.Z, 0.125, 0.875, 0., 0.5);
    public static final VoxelShape SOUTH_CENTER =
    createCollisionShape(Direction.Axis.Z, 0.5, 0.5, 0.5, 0.5);
    public static final VoxelShape OUTLINE_SOUTH_CENTER =
    createOutlineShape(Direction.Axis.Z, 0.5, 0.5, 0.5, 0.5);
    public static final VoxelShape SOUTH_UPPER =
    createCollisionShape(Direction.Axis.Z, 0.5, 0.875, 0.5, 0.5);
    public static final VoxelShape OUTLINE_SOUTH_UPPER =
    createOutlineShape(Direction.Axis.Z, 0.5, 0.875, 0.5, 0.5);
    public static final VoxelShape SOUTH_UPPEREAST =
    createCollisionShape(Direction.Axis.Z, 0.875, 0.875, 0.5, 0.5);
    public static final VoxelShape OUTLINE_SOUTH_UPPEREAST =
    createOutlineShape(Direction.Axis.Z, 0.875, 0.875, 0.5, 0.5);
    public static final VoxelShape SOUTH_EAST =
    createCollisionShape(Direction.Axis.Z, 0.875, 0.5, 0.5, 0.5);
    public static final VoxelShape OUTLINE_SOUTH_EAST =
    createOutlineShape(Direction.Axis.Z, 0.875, 0.5, 0.5, 0.5);
    public static final VoxelShape SOUTH_LOWEREAST =
    createCollisionShape(Direction.Axis.Z, 0.875, 0.125, 0.5, 0.5);
    public static final VoxelShape OUTLINE_SOUTH_LOWEREAST =
    createOutlineShape(Direction.Axis.Z, 0.875, 0.125, 0.5, 0.5);
    public static final VoxelShape SOUTH_LOWER =
    createCollisionShape(Direction.Axis.Z, 0.5, 0.125, 0.5, 0.5);
    public static final VoxelShape OUTLINE_SOUTH_LOWER =
    createOutlineShape(Direction.Axis.Z, 0.5, 0.125, 0.5, 0.5);
    public static final VoxelShape SOUTH_LOWERWEST =
    createCollisionShape(Direction.Axis.Z, 0.125, 0.125, 0.5, 0.5);
    public static final VoxelShape OUTLINE_SOUTH_LOWERWEST =
    createOutlineShape(Direction.Axis.Z, 0.125, 0.125, 0.5, 0.5);
    public static final VoxelShape SOUTH_WEST =
    createCollisionShape(Direction.Axis.Z, 0.125, 0.5, 0.5, 0.5);
    public static final VoxelShape OUTLINE_SOUTH_WEST =
    createOutlineShape(Direction.Axis.Z, 0.125, 0.5, 0.5, 0.5);
    public static final VoxelShape SOUTH_UPPERWEST =
    createCollisionShape(Direction.Axis.Z, 0.125, 0.875, 0.5, 0.5);
    public static final VoxelShape OUTLINE_SOUTH_UPPERWEST =
    createOutlineShape(Direction.Axis.Z, 0.125, 0.875, 0.5, 0.5);
    public static final VoxelShape WEST_CENTER =
    createCollisionShape(Direction.Axis.X, 0., 0.5, 0.5, 0.5);
    public static final VoxelShape OUTLINE_WEST_CENTER =
    createOutlineShape(Direction.Axis.X, 0., 0.5, 0.5, 0.5);
    public static final VoxelShape WEST_UPPER =
    createCollisionShape(Direction.Axis.X, 0., 0.875, 0.5, 0.5);
    public static final VoxelShape OUTLINE_WEST_UPPER =
    createOutlineShape(Direction.Axis.X, 0., 0.875, 0.5, 0.5);
    public static final VoxelShape WEST_UPPERSOUTH =
    createCollisionShape(Direction.Axis.X, 0., 0.875, 0.875, 0.5);
    public static final VoxelShape OUTLINE_WEST_UPPERSOUTH =
    createOutlineShape(Direction.Axis.X, 0., 0.875, 0.875, 0.5);
    public static final VoxelShape WEST_SOUTH =
    createCollisionShape(Direction.Axis.X, 0., 0.5, 0.875, 0.5);
    public static final VoxelShape OUTLINE_WEST_SOUTH =
    createOutlineShape(Direction.Axis.X, 0., 0.5, 0.875, 0.5);
    public static final VoxelShape WEST_LOWERSOUTH =
    createCollisionShape(Direction.Axis.X, 0., 0.125, 0.875, 0.5);
    public static final VoxelShape OUTLINE_WEST_LOWERSOUTH =
    createOutlineShape(Direction.Axis.X, 0., 0.125, 0.875, 0.5);
    public static final VoxelShape WEST_LOWER =
    createCollisionShape(Direction.Axis.X, 0., 0.125, 0.5, 0.5);
    public static final VoxelShape OUTLINE_WEST_LOWER =
    createOutlineShape(Direction.Axis.X, 0., 0.125, 0.5, 0.5);
    public static final VoxelShape WEST_LOWERNORTH =
    createCollisionShape(Direction.Axis.X, 0., 0.125, 0.125, 0.5);
    public static final VoxelShape OUTLINE_WEST_LOWERNORTH =
    createOutlineShape(Direction.Axis.X, 0., 0.125, 0.125, 0.5);
    public static final VoxelShape WEST_NORTH =
    createCollisionShape(Direction.Axis.X, 0., 0.5, 0.125, 0.5);
    public static final VoxelShape OUTLINE_WEST_NORTH =
    createOutlineShape(Direction.Axis.X, 0., 0.5, 0.125, 0.5);
    public static final VoxelShape WEST_UPPERNORTH =
    createCollisionShape(Direction.Axis.X, 0., 0.875, 0.125, 0.5);
    public static final VoxelShape OUTLINE_WEST_UPPERNORTH =
    createOutlineShape(Direction.Axis.X, 0., 0.875, 0.125, 0.5);
    public static final VoxelShape EAST_CENTER =
    createCollisionShape(Direction.Axis.X, 0.5, 0.5, 0.5, 0.5);
    public static final VoxelShape OUTLINE_EAST_CENTER =
    createOutlineShape(Direction.Axis.X, 0.5, 0.5, 0.5, 0.5);
    public static final VoxelShape EAST_UPPER =
    createCollisionShape(Direction.Axis.X, 0.5, 0.875, 0.5, 0.5);
    public static final VoxelShape OUTLINE_EAST_UPPER =
    createOutlineShape(Direction.Axis.X, 0.5, 0.875, 0.5, 0.5);
    public static final VoxelShape EAST_UPPERSOUTH =
    createCollisionShape(Direction.Axis.X, 0.5, 0.875, 0.875, 0.5);
    public static final VoxelShape OUTLINE_EAST_UPPERSOUTH =
    createOutlineShape(Direction.Axis.X, 0.5, 0.875, 0.875, 0.5);
    public static final VoxelShape EAST_SOUTH =
    createCollisionShape(Direction.Axis.X, 0.5, 0.5, 0.875, 0.5);
    public static final VoxelShape OUTLINE_EAST_SOUTH =
    createOutlineShape(Direction.Axis.X, 0.5, 0.5, 0.875, 0.5);
    public static final VoxelShape EAST_LOWERSOUTH =
    createCollisionShape(Direction.Axis.X, 0.5, 0.125, 0.875, 0.5);
    public static final VoxelShape OUTLINE_EAST_LOWERSOUTH =
    createOutlineShape(Direction.Axis.X, 0.5, 0.125, 0.875, 0.5);
    public static final VoxelShape EAST_LOWER =
    createCollisionShape(Direction.Axis.X, 0.5, 0.125, 0.5, 0.5);
    public static final VoxelShape OUTLINE_EAST_LOWER =
    createOutlineShape(Direction.Axis.X, 0.5, 0.125, 0.5, 0.5);
    public static final VoxelShape EAST_LOWERNORTH =
    createCollisionShape(Direction.Axis.X, 0.5, 0.125, 0.125, 0.5);
    public static final VoxelShape OUTLINE_EAST_LOWERNORTH =
    createOutlineShape(Direction.Axis.X, 0.5, 0.125, 0.125, 0.5);
    public static final VoxelShape EAST_NORTH =
    createCollisionShape(Direction.Axis.X, 0.5, 0.5, 0.125, 0.5);
    public static final VoxelShape OUTLINE_EAST_NORTH =
    createOutlineShape(Direction.Axis.X, 0.5, 0.5, 0.125, 0.5);
    public static final VoxelShape EAST_UPPERNORTH =
    createCollisionShape(Direction.Axis.X, 0.5, 0.875, 0.125, 0.5);
    public static final VoxelShape OUTLINE_EAST_UPPERNORTH =
    createOutlineShape(Direction.Axis.X, 0.5, 0.875, 0.125, 0.5);
    public static final VoxelShape X_CENTER =
    createCollisionShape(Direction.Axis.X, 0., 0.5, 0.5, 1.);
    public static final VoxelShape OUTLINE_X_CENTER =
    createOutlineShape(Direction.Axis.X, 0., 0.5, 0.5, 1.);
    public static final VoxelShape X_UPPER =
    createCollisionShape(Direction.Axis.X, 0., 0.875, 0.5, 1.);
    public static final VoxelShape OUTLINE_X_UPPER =
    createOutlineShape(Direction.Axis.X, 0., 0.875, 0.5, 1.);
    public static final VoxelShape X_UPPERSOUTH =
    createCollisionShape(Direction.Axis.X, 0., 0.875, 0.875, 1.);
    public static final VoxelShape OUTLINE_X_UPPERSOUTH =
    createOutlineShape(Direction.Axis.X, 0., 0.875, 0.875, 1.);
    public static final VoxelShape X_SOUTH =
    createCollisionShape(Direction.Axis.X, 0., 0.5, 0.875, 1.);
    public static final VoxelShape OUTLINE_X_SOUTH =
    createOutlineShape(Direction.Axis.X, 0., 0.5, 0.875, 1.);
    public static final VoxelShape X_LOWERSOUTH =
    createCollisionShape(Direction.Axis.X, 0., 0.125, 0.875, 1.);
    public static final VoxelShape OUTLINE_X_LOWERSOUTH =
    createOutlineShape(Direction.Axis.X, 0., 0.125, 0.875, 1.);
    public static final VoxelShape X_LOWER =
    createCollisionShape(Direction.Axis.X, 0., 0.125, 0.5, 1.);
    public static final VoxelShape OUTLINE_X_LOWER =
    createOutlineShape(Direction.Axis.X, 0., 0.125, 0.5, 1.);
    public static final VoxelShape X_LOWERNORTH =
    createCollisionShape(Direction.Axis.X, 0., 0.125, 0.125, 1.);
    public static final VoxelShape OUTLINE_X_LOWERNORTH =
    createOutlineShape(Direction.Axis.X, 0., 0.125, 0.125, 1.);
    public static final VoxelShape X_NORTH =
    createCollisionShape(Direction.Axis.X, 0., 0.5, 0.125, 1.);
    public static final VoxelShape OUTLINE_X_NORTH =
    createOutlineShape(Direction.Axis.X, 0., 0.5, 0.125, 1.);
    public static final VoxelShape X_UPPERNORTH =
    createCollisionShape(Direction.Axis.X, 0., 0.875, 0.125, 1.);
    public static final VoxelShape OUTLINE_X_UPPERNORTH =
    createOutlineShape(Direction.Axis.X, 0., 0.875, 0.125, 1.);
    public static final VoxelShape Y_CENTER =
    createCollisionShape(Direction.Axis.Y, 0.5, 0., 0.5, 1.);
    public static final VoxelShape OUTLINE_Y_CENTER =
    createOutlineShape(Direction.Axis.Y, 0.5, 0., 0.5, 1.);
    public static final VoxelShape Y_NORTH =
    createCollisionShape(Direction.Axis.Y, 0.5, 0., 0.125, 1.);
    public static final VoxelShape OUTLINE_Y_NORTH =
    createOutlineShape(Direction.Axis.Y, 0.5, 0., 0.125, 1.);
    public static final VoxelShape Y_NORTHEAST =
    createCollisionShape(Direction.Axis.Y, 0.875, 0., 0.125, 1.);
    public static final VoxelShape OUTLINE_Y_NORTHEAST =
    createOutlineShape(Direction.Axis.Y, 0.875, 0., 0.125, 1.);
    public static final VoxelShape Y_EAST =
    createCollisionShape(Direction.Axis.Y, 0.875, 0., 0.5, 1.);
    public static final VoxelShape OUTLINE_Y_EAST =
    createOutlineShape(Direction.Axis.Y, 0.875, 0., 0.5, 1.);
    public static final VoxelShape Y_SOUTHEAST =
    createCollisionShape(Direction.Axis.Y, 0.875, 0., 0.875, 1.);
    public static final VoxelShape OUTLINE_Y_SOUTHEAST =
    createOutlineShape(Direction.Axis.Y, 0.875, 0., 0.875, 1.);
    public static final VoxelShape Y_SOUTH =
    createCollisionShape(Direction.Axis.Y, 0.5, 0., 0.875, 1.);
    public static final VoxelShape OUTLINE_Y_SOUTH =
    createOutlineShape(Direction.Axis.Y, 0.5, 0., 0.875, 1.);
    public static final VoxelShape Y_SOUTHWEST =
    createCollisionShape(Direction.Axis.Y, 0.125, 0., 0.875, 1.);
    public static final VoxelShape OUTLINE_Y_SOUTHWEST =
    createOutlineShape(Direction.Axis.Y, 0.125, 0., 0.875, 1.);
    public static final VoxelShape Y_WEST =
    createCollisionShape(Direction.Axis.Y, 0.125, 0., 0.5, 1.);
    public static final VoxelShape OUTLINE_Y_WEST =
    createOutlineShape(Direction.Axis.Y, 0.125, 0., 0.5, 1.);
    public static final VoxelShape Y_NORTHWEST =
    createCollisionShape(Direction.Axis.Y, 0.125, 0., 0.125, 1.);
    public static final VoxelShape OUTLINE_Y_NORTHWEST =
    createOutlineShape(Direction.Axis.Y, 0.125, 0., 0.125, 1.);
    public static final VoxelShape Z_CENTER =
    createCollisionShape(Direction.Axis.Z, 0.5, 0.5, 0., 1.);
    public static final VoxelShape OUTLINE_Z_CENTER =
    createOutlineShape(Direction.Axis.Z, 0.5, 0.5, 0., 1.);
    public static final VoxelShape Z_UPPER =
    createCollisionShape(Direction.Axis.Z, 0.5, 0.875, 0., 1.);
    public static final VoxelShape OUTLINE_Z_UPPER =
    createOutlineShape(Direction.Axis.Z, 0.5, 0.875, 0., 1.);
    public static final VoxelShape Z_UPPEREAST =
    createCollisionShape(Direction.Axis.Z, 0.875, 0.875, 0., 1.);
    public static final VoxelShape OUTLINE_Z_UPPEREAST =
    createOutlineShape(Direction.Axis.Z, 0.875, 0.875, 0., 1.);
    public static final VoxelShape Z_EAST =
    createCollisionShape(Direction.Axis.Z, 0.875, 0.5, 0., 1.);
    public static final VoxelShape OUTLINE_Z_EAST =
    createOutlineShape(Direction.Axis.Z, 0.875, 0.5, 0., 1.);
    public static final VoxelShape Z_LOWEREAST =
    createCollisionShape(Direction.Axis.Z, 0.875, 0.125, 0., 1.);
    public static final VoxelShape OUTLINE_Z_LOWEREAST =
    createOutlineShape(Direction.Axis.Z, 0.875, 0.125, 0., 1.);
    public static final VoxelShape Z_LOWER =
    createCollisionShape(Direction.Axis.Z, 0.5, 0.125, 0., 1.);
    public static final VoxelShape OUTLINE_Z_LOWER =
    createOutlineShape(Direction.Axis.Z, 0.5, 0.125, 0., 1.);
    public static final VoxelShape Z_LOWERWEST =
    createCollisionShape(Direction.Axis.Z, 0.125, 0.125, 0., 1.);
    public static final VoxelShape OUTLINE_Z_LOWERWEST =
    createOutlineShape(Direction.Axis.Z, 0.125, 0.125, 0., 1.);
    public static final VoxelShape Z_WEST =
    createCollisionShape(Direction.Axis.Z, 0.125, 0.5, 0., 1.);
    public static final VoxelShape OUTLINE_Z_WEST =
    createOutlineShape(Direction.Axis.Z, 0.125, 0.5, 0., 1.);
    public static final VoxelShape Z_UPPERWEST =
    createCollisionShape(Direction.Axis.Z, 0.125, 0.875, 0., 1.);
    public static final VoxelShape OUTLINE_Z_UPPERWEST =
    createOutlineShape(Direction.Axis.Z, 0.125, 0.875, 0., 1.);

    public static final VoxelShape INTERSECT_CENTER = union(
        cuboid(0.375, 0.4375, 0.4375, 0.625, 0.5625, 0.5625), union(
            cuboid(0.4375, 0.375, 0.4375, 0.5625, 0.625, 0.5625),
            cuboid(0.4375, 0.4375, 0.375, 0.5625, 0.5625, 0.625)
        )
    );
    public static final VoxelShape INTERSECT_UPPER =
    INTERSECT_CENTER.offset(0, 0.375, 0);
    public static final VoxelShape INTERSECT_UPPERNORTH =
    INTERSECT_CENTER.offset(0, 0.375, -0.375);
    public static final VoxelShape INTERSECT_UPPERNORTHEAST =
    INTERSECT_CENTER.offset(0.375, 0.375, -0.375);

    protected AbstractCylindricalRodBlock(Settings settings) {
        super(settings);
    }

    @Override
    public BlockState getStateForNeighborUpdate(
        BlockState state, WorldView world, ScheduledTickView tickView,
        BlockPos pos, Direction direction, BlockPos neighborPos,
        BlockState neighborState, Random random
    ) {
        FluidState fs = state.getFluidState();
        if (!fs.isEmpty()) {
            Fluid fluid = fs.getFluid();
            tickView.scheduleFluidTick(pos, fluid, fluid.getTickRate(world));
        }
        return super.getStateForNeighborUpdate(
            state, world, tickView, pos, direction, neighborPos, neighborState,
            random
        );
    }
}

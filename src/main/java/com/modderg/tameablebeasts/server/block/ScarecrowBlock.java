package com.modderg.tameablebeasts.server.block;

import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ScarecrowBlock extends HorizontalDirectionalBlock {
  private static final VoxelShape SHAPE =
      Stream.of(
              Block.box(2.0, 17.0, 2.0, 14.0, 29.0, 14.0),
              Block.box(6.5, 0.0, 6.5, 9.5, 17.0, 9.5),
              Block.box(4.0, 5.0, 4.5, 4.0, 17.0, 11.5),
              Block.box(12.0, 5.0, 4.5, 12.0, 17.0, 11.5),
              Block.box(4.0, 5.0, 4.5, 12.0, 17.0, 4.5),
              Block.box(7.0, 3.0, 4.5, 8.0, 5.0, 4.5),
              Block.box(5.0, 3.0, 4.5, 6.0, 5.0, 4.5),
              Block.box(12.0, 3.0, 5.375, 12.0, 5.0, 6.275),
              Block.box(12.0, 3.0, 7.1, 12.0, 5.0, 8.0),
              Block.box(12.0, 3.0, 8.875, 12.0, 5.0, 9.775),
              Block.box(12.0, 3.0, 10.6, 12.0, 5.0, 11.5),
              Block.box(4.0, 3.0, 4.475, 4.0, 5.0, 5.375),
              Block.box(4.0, 3.0, 7.975, 4.0, 5.0, 8.875),
              Block.box(4.0, 3.0, 6.25, 4.0, 5.0, 7.15),
              Block.box(4.0, 3.0, 9.7, 4.0, 5.0, 10.6),
              Block.box(9.0, 3.0, 4.5, 10.0, 5.0, 4.5),
              Block.box(4.0, 3.0, 11.5, 5.0, 5.0, 11.5),
              Block.box(6.0, 3.0, 11.5, 7.0, 5.0, 11.5),
              Block.box(10.0, 3.0, 11.5, 11.0, 5.0, 11.5),
              Block.box(8.0, 3.0, 11.5, 9.0, 5.0, 11.5),
              Block.box(4.0, 5.0, 11.5, 12.0, 17.0, 11.5),
              Block.box(3.8, 12.8, 4.3, 12.2, 14.2, 11.7),
              Block.box(3.8, 7.8, 4.3, 12.2, 9.2, 11.7))
          .reduce((v1, v2) -> Shapes.join(v1, v2, BooleanOp.OR))
          .get();

  public ScarecrowBlock(Properties p_54120_) {
    super(p_54120_);
  }

  public VoxelShape getShape(
      BlockState p_60555_, BlockGetter p_60556_, BlockPos p_60557_, CollisionContext p_60558_) {
    return SHAPE;
  }

  public RenderShape getRenderShape(BlockState p_49232_) {
    return RenderShape.MODEL;
  }

  protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
    builder.add(new Property[] {BlockStateProperties.HORIZONTAL_FACING});
  }

  @Nullable
  public BlockState getStateForPlacement(BlockPlaceContext context) {
    return (BlockState)
        this.defaultBlockState()
            .setValue(
                BlockStateProperties.HORIZONTAL_FACING,
                context.getHorizontalDirection().getOpposite());
  }
}

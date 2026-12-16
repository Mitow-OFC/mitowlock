package dev.mitowlock.goal;

import dev.mitowlock.MitowLock;
import dev.mitowlock.item.FlowAppearance;
import dev.mitowlock.score.ScoreEntity;
import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.entity.player.Player;

import static dev.mitowlock.goal.GoalGeometry.*;

public class GoalBlock extends Block {
    public static final DirectionProperty DEPTH = BlockStateProperties.HORIZONTAL_FACING;
    private static final IntegerProperty PART = IntegerProperty.create("part", 1, CELLS.size()-1);
    private static final IntegerProperty BOARD_PART = IntegerProperty.create("part", 1, BOARD.size()-1);
    private static final Component GOAL_NAME=FlowAppearance.makeName("sᴛᴀᴅɪᴜᴍ ɢᴏᴀʟ",0xFAFCFF,0xAEC9E4,0x8198B5);
    private static final Component BOARD_NAME=FlowAppearance.makeName("sᴄᴏʀᴇʙᴏᴀʀᴅ",0xFFFFFF,0xBABCC5,0x76788B);
    final boolean board;
    final List<Cell> cells;
    private final IntegerProperty partKey;
    private static final ThreadLocal<Boolean> REMOVING = ThreadLocal.withInitial(() -> false);

    private GoalBlock(boolean board) {
        super(Properties.of().strength(1.4f,5).sound(SoundType.METAL).noOcclusion()
                .pushReaction(PushReaction.BLOCK).isSuffocating((s,w,p)->false)
                .isViewBlocking((s,w,p)->false).isRedstoneConductor((s,w,p)->false));
        this.board=board;
        cells=board?BOARD:CELLS;
        partKey=board?BOARD_PART:PART;
    }

    public BlockPos root(BlockState state,BlockPos pos) {
        return pos.subtract(cells.get(state.getOptionalValue(partKey).orElse(0)).at(BlockPos.ZERO,state.getValue(DEPTH)));
    }

    @Override public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if(!board || !player.mayBuild() || !level.mayInteract(player,pos))return InteractionResult.PASS;
        if(!(level.getBlockEntity(root(state,pos)) instanceof ScoreEntity score))return InteractionResult.PASS;
        if(level.isClientSide)dev.mitowlock.client.ScoreScreen.open(pos,score);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
        builder.add(DEPTH);
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }
    @Override public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return true; }
    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) { return 0; }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return cells.get(state.getOptionalValue(partKey).orElse(0)).shape(state.getValue(DEPTH));
    }
    @Override public ItemStack getCloneItemStack(BlockState state, HitResult hit, BlockGetter world, BlockPos pos, Player player) {
        return new ItemStack(board?MitowLock.SCORE_ITEM.get():MitowLock.GOAL_ITEM.get());
    }
    final BlockState state(int index,Direction d) {
        if(board)return (index==0?MitowLock.SCORE.get().defaultBlockState():MitowLock.SCORE_PART.get().defaultBlockState().setValue(BOARD_PART,index)).setValue(DEPTH,d);
        return (index==0?MitowLock.GOAL.get().defaultBlockState():
                MitowLock.GOAL_PART.get().defaultBlockState().setValue(PART,index)).setValue(DEPTH,d);
    }

    @Override public void onRemove(BlockState old,Level level,BlockPos pos,BlockState replacement,boolean moving) {
        super.onRemove(old,level,pos,replacement,moving);
        if(level.isClientSide || old.is(replacement.getBlock()) || REMOVING.get())return;
        Direction d=old.getValue(DEPTH);
        int n=old.getOptionalValue(partKey).orElse(0);
        BlockPos root=root(old,pos);
        REMOVING.set(true);
        try {
            for(int i=0;i<cells.size();i++) {
                if(i==n)continue;
                BlockPos part=cells.get(i).at(root,d);
                if(level.getBlockState(part)==state(i,d)) level.removeBlock(part,false);
            }
        } finally { REMOVING.remove(); }
    }

    public static final class Part extends GoalBlock {
        public Part() { super(false); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(PART);
        }
    }

    public static final class BoardPart extends GoalBlock {
        public BoardPart(){ super(true); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){
            super.createBlockStateDefinition(builder);
            builder.add(BOARD_PART);
        }
    }

    public static final class Root extends GoalBlock implements EntityBlock {
        public Root(){ this(false); }
        public Root(boolean board){super(board);}
        @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s) { return board?new ScoreEntity(p,s):new GoalEntity(p,s); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return state(0,ctx.getHorizontalDirection());
        }
        @Override public void setPlacedBy(Level level,BlockPos root,BlockState state,LivingEntity player,ItemStack stack) {
            if(level.isClientSide)return;
            Direction d=state.getValue(DEPTH);
            for(int i=1;i<cells.size();i++)
                level.setBlock(cells.get(i).at(root,d),state(i,d),Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        }
    }

    public static final class Item extends BlockItem {
        public Item() { this(MitowLock.GOAL.get()); }
        public Item(Root block){super(block,new Properties());}
        @Override public Component getName(ItemStack stack){return getDescription();}
        @Override public Component getDescription(){return ((GoalBlock)getBlock()).board?BOARD_NAME:GOAL_NAME;}
        @Override public BlockPlaceContext updatePlacementContext(BlockPlaceContext ctx) {
            Direction d=ctx.getHorizontalDirection();
            GoalBlock block=(GoalBlock)getBlock();
            var cells=block.cells;
            BlockPos root=ctx.getClickedPos().relative(d,block.board?0:REAR);
            Level level=ctx.getLevel();
            Player player=ctx.getPlayer();
            for(int i=0;i<cells.size();i++){
                BlockPos p=cells.get(i).at(root,d);
                if(level.isOutsideBuildHeight(p)||!level.getWorldBorder().isWithinBounds(p)||!level.hasChunkAt(p)
                        || !level.getBlockState(p).canBeReplaced(ctx) || !level.getFluidState(p).isEmpty()
                        || (player!=null && !level.mayInteract(player,p))
                        || !level.isUnobstructed(block.state(i,d),p,CollisionContext.empty())){
                    if(player!=null && level.isClientSide)
                        player.displayClientMessage(Component.translatable(block.board?"message.mitowlock.score_blocked":"message.mitowlock.goal_blocked",p.getX(),p.getY(),p.getZ()),true);
                    return null;
                }
            }
            return BlockPlaceContext.at(ctx,root,Direction.UP);
        }
    }
}

package dev.mitowlock.score;

import dev.mitowlock.MitowLock;
import dev.mitowlock.goal.GoalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ScoreEntity extends BlockEntity {
    public static final int MAX=999;
    private int left,right;
    public ScoreEntity(BlockPos pos,BlockState state){super(MitowLock.SCORE_ENTITY.get(),pos,state);}
    public int left(){return left;}
    public int right(){return right;}
    @Override public AABB getRenderBoundingBox(){return new AABB(worldPosition).inflate(7,0,7).expandTowards(0,7,0);}
    @Override public void load(CompoundTag tag){
        super.load(tag);
        left=Mth.clamp(tag.getInt("Left"),0,MAX);
        right=Mth.clamp(tag.getInt("Right"),0,MAX);
    }
    @Override protected void saveAdditional(CompoundTag tag){
        super.saveAdditional(tag);
        tag.putInt("Left",left);
        tag.putInt("Right",right);
    }
    @Override public CompoundTag getUpdateTag(){return saveWithoutMetadata();}
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket(){return ClientboundBlockEntityDataPacket.create(this);}

    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(
            ResourceLocation.tryBuild(MitowLock.MOD_ID,"score"),()->"1","1"::equals,"1"::equals);
    public record Edit(BlockPos part, BlockPos root, int left, int right){
        public void send(){CHANNEL.sendToServer(this);}
    }
    public static void register(){
        CHANNEL.messageBuilder(Edit.class,0,NetworkDirection.PLAY_TO_SERVER)
                .encoder((e,b)->b.writeBlockPos(e.part).writeBlockPos(e.root).writeVarInt(e.left).writeVarInt(e.right))
                .decoder(b->new Edit(b.readBlockPos(),b.readBlockPos(),b.readVarInt(),b.readVarInt()))
                .consumerMainThread((e,ctx)->{
                    var player=ctx.get().getSender();
                    if(player==null||!player.mayBuild()||player.isSpectator()||!player.isAlive()
                            ||e.left<0||e.left>MAX||e.right<0||e.right>MAX||!player.canReach(e.part,1))return;
                    var level=player.serverLevel();
                    if(!level.hasChunkAt(e.part)||!level.hasChunkAt(e.root)
                            ||!level.mayInteract(player,e.part)||!level.mayInteract(player,e.root))return;
                    var state=level.getBlockState(e.part);
                    if(!(state.is(MitowLock.SCORE.get())||state.is(MitowLock.SCORE_PART.get()))
                            ||!((GoalBlock)state.getBlock()).root(state,e.part).equals(e.root)
                            ||!(level.getBlockEntity(e.root) instanceof ScoreEntity board))return;
                    if(board.left==e.left && board.right==e.right)return;
                    board.left=e.left;
                    board.right=e.right;
                    board.setChanged();
                    level.sendBlockUpdated(e.root,board.getBlockState(),board.getBlockState(),Block.UPDATE_CLIENTS);
                }).add();
    }
}

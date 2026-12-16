package dev.mitowlock.client;

import dev.mitowlock.MitowLock;
import dev.mitowlock.score.ScoreEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

public final class ScoreScreen extends Screen {
    private final BlockPos part,root;
    private int left,right;
    private EditBox a,b;
    private ScoreScreen(BlockPos part, ScoreEntity board){
        super(MitowLock.SCORE_ITEM.get().getDescription());
        this.part=part.immutable();
        root=board.getBlockPos();
        left=board.left();
        right=board.right();
    }
    public static void open(BlockPos part,ScoreEntity board){
        Minecraft.getInstance().setScreen(new ScoreScreen(part,board));
    }
    private static Component label(String key){return Component.translatable("score.mitowlock."+key);}
    private void button(int x,int y,int w,Component text,Runnable action){
        addRenderableWidget(Button.builder(text,btn->action.run()).bounds(x,y,w,20).build());
    }
    private EditBox input(int x,int y,int value,String side){
        EditBox box=new EditBox(font,x-18,y,36,20,label(side));
        box.setMaxLength(3);
        box.setFilter(s->s.chars().allMatch(c->c>='0'&&c<='9'));
        box.setValue(Integer.toString(value));
        box.setResponder(s->{
            int score=s.isEmpty()?0:Integer.parseInt(s);
            if(side.equals("left"))left=score;else right=score;
        });
        button(x-40,y,20,Component.literal("-"),()->adjust(box,-1));
        addRenderableWidget(box);
        button(x+20,y,20,Component.literal("+"),()->adjust(box,1));
        return box;
    }
    private static void adjust(EditBox box,int step){
        int value=box.getValue().isEmpty()?0:Integer.parseInt(box.getValue());
        box.setValue(Integer.toString(Mth.clamp(value+step,0,ScoreEntity.MAX)));
    }
    @Override protected void init(){
        int x=width/2,y=height/2;
        a=input(x-50,y-2,left,"left");
        b=input(x+50,y-2,right,"right");
        button(x-90,y+29,52,label("reset"),()->{a.setValue("0");b.setValue("0");});
        button(x-35,y+29,60,Component.translatable("gui.cancel"),this::onClose);
        button(x+28,y+29,62,label("save"),this::save);
        setInitialFocus(a);
        a.setHighlightPos(0);
    }
    private void save(){
        new ScoreEntity.Edit(part,root,left,right).send();
        onClose();
    }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(key==GLFW.GLFW_KEY_ENTER||key==GLFW.GLFW_KEY_KP_ENTER){save();return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){a.tick();b.tick();}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);
        int x=width/2,y=height/2;
        g.fill(x-102,y-60,x+102,y+59,0xFF69B0EA);
        g.fillGradient(x-101,y-59,x+101,y+58,0xFF123556,0xFF081326);
        g.fill(x-94,y-54,x+94,y-22,0xFF12141A);
        // Use native pixel text in the editor, independent of world bloom.
        g.pose().pushPose();
        g.pose().translate(x,y-45,0);
        g.pose().scale(2,2,1);
        g.drawCenteredString(font,Integer.toString(left),-25,0,0xFFFFFF);
        g.drawCenteredString(font,"-",0,0,0x90B6D4);
        g.drawCenteredString(font,Integer.toString(right),25,0,0xFFFFFF);
        g.pose().popPose();
        g.drawCenteredString(font,label("left"),x-50,y-15,0xD2EBFF);
        g.drawCenteredString(font,label("right"),x+50,y-15,0xD2EBFF);
        g.drawCenteredString(font,"-",x,y+4,0xFFFFFF);
        super.render(g,mx,my,partial);
    }
}

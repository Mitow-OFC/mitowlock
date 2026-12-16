package dev.mitowlock.client.vfx;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Do not resolve a BBS superclass on a plain Forge install. */
public final class VfxBootstrap {
    private static void load(String entry){
        try{
            Class.forName("mchorse.bbs_mod.BBSMod",false,VfxBootstrap.class.getClassLoader());
            Class.forName("dev.mitowlock.client.vfx."+entry).getMethod("register").invoke(null);
        }catch(ClassNotFoundException absent){
            if(!absent.getMessage().contains("mchorse.bbs_mod.BBSMod"))LogUtils.getLogger().error("Missing VFX bridge",absent);
        }catch(ReflectiveOperationException|LinkageError ex){
            LogUtils.getLogger().error("Could not register Mitow VFX with BBS FS",ex);
        }
    }
    public static void common(FMLCommonSetupEvent e){e.enqueueWork(()->load("VfxForm"));}
    public static void client(FMLClientSetupEvent e){e.enqueueWork(()->load("VfxEditor"));}
}

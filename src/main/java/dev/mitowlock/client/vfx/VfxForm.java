package dev.mitowlock.client.vfx;

import mchorse.bbs_mod.forms.FormArchitect;
import mchorse.bbs_mod.settings.values.base.BaseValue;
import mchorse.bbs_mod.data.types.BaseType;
import mchorse.bbs_mod.data.types.MapType;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.resources.Link;
import mchorse.bbs_mod.settings.values.core.ValueColor;
import mchorse.bbs_mod.settings.values.numeric.*;
import mchorse.bbs_mod.ui.utils.icons.*;
import mchorse.bbs_mod.utils.colors.Color;

import java.util.function.IntSupplier;

/** Ordinary BBS values so copies, body parts and property tracks use its native codec. */
public final class VfxForm extends Form {
    public static final Link ID=Link.create("mitowlock:vfx");
    public static void register() {
        // The raw BBS entrypoint implements Fabric's ModInitializer, absent on a Forge compile path.
        FormArchitect forms;
        try {
            forms=(FormArchitect)Class.forName("mchorse.bbs_mod.BBSMod").getMethod("getForms").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("BBS form registry unavailable",e);
        }
        if(forms!=null && forms.getTypeClass(ID)==null)forms.register(ID,VfxForm.class);
    }

    public final ValueInt style=new ValueInt("style",0,0,65535);
    public final ValueInt effect=new ValueInt("vfx",0,0,65535);
    public final ValueInt mode=new ValueInt("mode",0,0,2);
    public final ValueInt variant=new ValueInt("variant",0,0,65535);
    public final ValueFloat size=new ValueFloat("scale",1f,.01f,100f);
    public final ValueColor tint=new ValueColor("color",new Color(1,1,1,1));
    public final ValueFloat power=new ValueFloat("intensity",1f,0f,5f);
    public final ValueFloat transparency=new ValueFloat("transparency",0f,0f,1f);
    public final ValueBoolean repeat=new ValueBoolean("loop",false);
    public final ValueFloat duration=new ValueFloat("duration",30f,1f,72000f);
    public final ValueBoolean active=new ValueBoolean("active",true);
    public final ValueInt start=new ValueInt("start",0,0,Integer.MAX_VALUE);
    public final ValueBoolean flash=new ValueBoolean("flash",true);
    private transient IntSupplier paletteCursor;

    public VfxForm(){
        add(style);add(effect);add(mode);add(variant);add(size);add(tint);
        add(power);add(transparency);add(repeat);add(duration);add(active);add(start);add(flash);
        name.set("VFX");
        shaderShadow.set(false);
    }
    @Override public void preNotify(BaseValue value,int flag){
        try {
            super.preNotify(value,flag);
        } catch (NullPointerException failure) {
            // FS 2.7 walks the entire dashboard for undo, including an empty replay panel.
            // Only that missing snapshot may be skipped. The actual value setter still runs.
            StackTraceElement[] stack=failure.getStackTrace();
            if(stack.length==0 || !stack[0].getClassName().equals("mchorse.bbs_mod.ui.film.replays.UIReplaysEditor")
                || !stack[0].getMethodName().equals("collectUndoData")
                || failure.getMessage()==null || !failure.getMessage().contains("this.film"))throw failure;
        }
    }
    static VfxForm palette(IntSupplier cursor){
        var f=new VfxForm();
        f.paletteCursor=cursor;
        return f;
    }
    @Override public BaseType toData(){
        BaseType data=super.toData();
        // Only the palette prototype stamps a copy. Save/load and replay rebuilds preserve start.
        if(paletteCursor!=null && data instanceof MapType map)map.putInt("start",paletteCursor.getAsInt());
        return data;
    }
    @Override public Icon getIcon(){return Icons.MATERIAL;}
    @Override public String getDefaultDisplayName(){return "VFX";}
}

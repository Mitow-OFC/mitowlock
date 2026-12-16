package dev.mitowlock.client.vfx;

import java.util.List;

/** Append-only IDs: changing list order would reinterpret existing BBS films. */
public final class Effects {
    public interface Effect {
        String name();
        List<String> variants();
        void draw(VfxBatch batch, Frame frame);
    }
    public record Frame(float phase,int variant,float strength,float alpha,int color,boolean flash){}
    private record Style(String name,List<Effect> effects){}
    private static final List<Style> STYLES=List.of(new Style("Isagi",List.of(new DirectShot())));
    public static List<String> styles(){return STYLES.stream().map(Style::name).toList();}
    public static List<String> names(int style){return style(style).effects.stream().map(Effect::name).toList();}
    private static Style style(int id){return STYLES.get(id>=0&&id<STYLES.size()?id:0);}
    public static Effect get(int style,int effect){
        var items=style(style).effects;
        return items.get(effect>=0&&effect<items.size()?effect:0);
    }
    public static float phase(float tick,float start,float duration,boolean loop){
        if(!Float.isFinite(tick)||!Float.isFinite(duration)||duration<=0||tick<start)return -1;
        float age=tick-start;
        return !loop && age>=duration?-1:(age%duration)/duration;
    }
}

package dev.mitowlock.client.vfx;

import dev.mitowlock.client.GoalActors;
import mchorse.bbs_mod.film.BaseFilmController;
import mchorse.bbs_mod.film.replays.Replay;
import mchorse.bbs_mod.film.replays.tracks.TrackId;
import mchorse.bbs_mod.forms.FormUtils;
import mchorse.bbs_mod.forms.entities.IEntity;
import mchorse.bbs_mod.forms.forms.Form;
import mchorse.bbs_mod.ui.film.controller.FilmEditorController;
import mchorse.bbs_mod.utils.keyframes.Keyframe;
import java.util.List;

final class VfxClock {
    record Take(BaseFilmController film,Replay replay,float time,float start){}
    static int cursor(){return Math.max(0,editorTick());}
    static int editorTick(){
        for(Object c:GoalActors.films())if(c instanceof FilmEditorController editor && editor.film!=null)
            return Math.max(0,editor.getTick());
        return -1;
    }
    static Take find(IEntity actor,VfxForm form,float delta){
        for(Object c:GoalActors.films()){
            if(!(c instanceof BaseFilmController film)||film.film==null)continue;
            for(Replay replay:film.film.replays.getList()){
                if(film.getEntities().get(replay.getId())!=actor)continue;
                // BBS supplies editor subframes, frozen world takes and export samples here.
                float now=replay.getTick(film.getTick())+delta;
                float start=form.start.get();
                for(Form part=form;part!=null;part=part.getParentForm()){
                    String path=FormUtils.getPath(part);
                    start=Math.max(start,activation(replay,path,"visible",now));
                    if(part==form)start=Math.max(start,activation(replay,path,"active",now));
                }
                return new Take(film,replay,now,start);
            }
        }
        return null;
    }
    @SuppressWarnings("unchecked")
    private static float activation(Replay replay,String path,String property,float now){
        var channel=replay.properties.get(TrackId.property(path,property));
        if(channel==null)return 0;
        List<Keyframe<?>> frames=channel.getKeyframes();
        boolean on=true;
        float start=0;
        for(var key:frames){
            if(key.getTick()>now)break;
            boolean next=Boolean.TRUE.equals(key.getValue());
            if(next&&!on)start=key.getTick();
            on=next;
        }
        return on?start:Float.POSITIVE_INFINITY;
    }
}

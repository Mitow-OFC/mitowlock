package dev.mitowlock.client.vfx;

import mchorse.bbs_mod.api.client.events.*;
import mchorse.bbs_mod.forms.FormCategories;
import mchorse.bbs_mod.forms.categories.FormCategory;
import mchorse.bbs_mod.forms.sections.FormSection;
import mchorse.bbs_mod.l10n.keys.IKey;
import mchorse.bbs_mod.ui.framework.UIContext;
import mchorse.bbs_mod.settings.values.numeric.ValueInt;
import mchorse.bbs_mod.ui.forms.editors.forms.UIForm;
import mchorse.bbs_mod.ui.forms.editors.panels.UIFormPanel;
import mchorse.bbs_mod.ui.framework.elements.buttons.UIButton;
import mchorse.bbs_mod.ui.framework.elements.overlay.*;
import mchorse.bbs_mod.ui.utils.UI;
import mchorse.bbs_mod.ui.utils.icons.Icons;
import mchorse.bbs_mod.ui.utils.values.UIValues;
import java.util.List;
import java.util.function.Supplier;

public final class VfxEditor extends UIForm<VfxForm> {
    public static void register(){
        VfxForm.register();
        new RegisterFormRenderersEvent().register(VfxForm.class,VfxRenderer::new);
        new RegisterFormEditorsEvent().register(VfxForm.class,VfxEditor::new);
        new RegisterFormSectionsEvent().register(Section::new);
        com.mojang.logging.LogUtils.getLogger().info("[Mitow Lock] VFX palette registered");
    }
    private static final class Section extends FormSection {
        private List<FormCategory> categories=List.of();
        Section(FormCategories parent){super(parent);}
        @Override public void initiate(){
            var tab=new FormCategory(IKey.constant("Mitow Lock"),parent.preferences.visible("mitowlock")).icon(Icons.MATERIAL);
            tab.addForm(VfxForm.palette(VfxClock::cursor));
            categories=List.of(tab);
        }
        @Override public List<FormCategory> getCategories(){return categories;}
    }
    public VfxEditor(){
        defaultPanel=new Panel(this);
        registerPanel(defaultPanel,IKey.constant("VFX"),Icons.MATERIAL);
        registerDefaultPanels(); // native XYZ transform, pivot, attachment and material tools
    }

    private static final class Panel extends UIFormPanel<VfxForm>{
        private final UIButton atCursor;
        @Override public void render(UIContext context){
            atCursor.setEnabled(form!=null && VfxClock.editorTick()>=0);
            super.render(context);
        }
        Panel(UIForm editor){
            super(editor);
            options.minW(164);
            atCursor=new UIButton(()->VfxClock.editorTick()<0?"Abra um filme":"Iniciar no cursor",b->{
                // Recheck on click: the film can close after the last UI frame.
                int tick=VfxClock.editorTick();
                if(form!=null && tick>=0 && tick!=form.start.get())form.start.set(tick);
            });
            atCursor.setEnabled(false);
            choice("Estilo",()->form.style,Effects::styles);
            choice("VFX",()->form.effect,()->Effects.names(form.style.get()));
            choice("Modo",()->form.mode,()->List.of("Modelo","Jogador","Cenário"));
            choice("Variante",()->form.variant,()->Effects.get(form.style.get(),form.effect.get()).variants());
            options.add(UI.labelRow(key("Escala"), 62, UIValues.trackpad(()->form.size).limit(.01,100)),
                UI.labelRow(key("Cor"), 62, UIValues.color(()->form.tint)),
                UI.labelRow(key("Intensidade"), 62, UIValues.trackpad(()->form.power).limit(0,5)),
                UI.labelRow(key("Transparência"), 62, UIValues.trackpad(()->form.transparency).limit(0,1)),
                UIValues.toggle(key("Ativo"),()->form.active),
                UIValues.toggle(key("Loop"),()->form.repeat),
                UIValues.toggle(key("Flash de impacto"),()->form.flash),
                UI.labelRow(key("Duração (ticks)"), 62, UIValues.trackpad(()->form.duration).limit(1,72000)),
                UI.labelRow(key("Início (tick)"), 62, UIValues.trackpad(()->form.start).limit(0).integer()),
                atCursor,
                UI.label(key("20 ticks = 1 segundo")),
                UI.label(key("XYZ e rotação em Geral")));
        }
        static IKey key(String text){return IKey.constant(text);}
        private void choice(String title,Supplier<ValueInt> value,Supplier<List<String>> list){
            IKey caption=()->{
                if(form==null)return title;
                var items=list.get();
                return title+" · "+items.get(Math.min(items.size()-1,value.get().get()));
            };
            options.add(new UIButton(caption,b->{
                var items=list.get();
                UIOverlay.addOverlay(getContext(),new UIStringOverlayPanel(key(title),false,items,name->{
                    int index=items.indexOf(name);
                    if(index<0)return;
                    ValueInt changed=value.get();
                    if(changed.get()==index)return;
                    changed.set(index);
                    if(changed==form.style)form.effect.set(0);
                    if(changed==form.style||changed==form.effect)form.variant.set(0);
                }));
            }));
        }
    }
}

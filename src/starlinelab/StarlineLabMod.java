package starlinelab;

import arc.*;
import arc.util.*;
import arc.util.Log;
import arc.util.Time;
import arc.util.Scaling;

import mindustry.*;
import mindustry.content.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.mod.*;
import mindustry.ui.dialogs.*;

import mindustry.game.EventType.ClientLoadEvent;

import arc.scene.ui.Image;
import arc.scene.ui.layout.Table;

import arc.scene.actions.Actions;

import arc.graphics.g2d.*;

import arc.graphics.Color;
import mindustry.Vars;
import mindustry.ctype.ContentType;
import mindustry.type.Planet;
import mindustry.content.Planets;
import arc.scene.event.Touchable;


public class StarlineLabMod extends Mod{

    private Table logoTable;

    public StarlineLabMod(){
        Log.info("Loaded StarlineLabMod constructor.");

        //listen for game load event
        Events.on(ClientLoadEvent.class, e -> {
            //show dialog upon startup
            Time.runTask(10f, () -> {
                BaseDialog dialog = new BaseDialog("frog");
                dialog.cont.add("behold").row();
                //mod sprites are prefixed with the mod name (this mod is called 'example-java-mod' in its config)
                dialog.cont.image(Core.atlas.find("starline-lab-frog")).pad(20f).row();
                dialog.cont.button("Джонни, я тебя Вижу!!! / Jonny, I See You!!!", dialog::hide).size(200f, 50f);
                dialog.show();
            });
        });
    }

    @Override
    public void loadContent(){
        Log.info("Loading some example content.");
        Events.on(ClientLoadEvent.class, e -> {
            Time.runTask(10f, () -> {
                addLogo();
                fixNoctisPlanetVisual();
            });
        });
    }

    private void addLogo() {
        // ВАЖНО -- имя региона почти всегда с префиксом имени мода
        // Если файл sprites/logo.png -- то find("starline-lab-logo")
        TextureRegion logo = Core.atlas.find("starline-lab-logo");

        if(logo == Core.atlas.find("error")){
            Log.err("[starline-lab] Logo not found: starline-lab-logo");
            return;
        }
        if(isNewHorizonEnabled()){
            Log.info("[starline-lab] Logo not found: starline-lab-logo");
        } else {
            Log.info("[starline-lab] Мод {NewHorizon} - не найден | Mod {NewHorizon} - not found");
        }

        if(logoTable != null){
            logoTable.remove();
            logoTable = null;
        }

        Table table = new Table();
        logoTable = table;

        table.setFillParent(true);
        table.top();
        table.touchable = Touchable.disabled; // чтобы не мешало кликам по меню

        // ВАЖНО -- показываем ТОЛЬКО когда мы в меню
        table.visibility = () -> Vars.state.isMenu();

        Image image = new Image(logo);
        image.setScaling(Scaling.fit);

        // float topPad = isNewHorizonEnabled() ? -50f : 60f;
        float topPad = -30f;
        float sizeX = isNewHorizonEnabled() ? 300f : 800f;
        float sizeY = isNewHorizonEnabled() ? 50f : 300f;
        table.add(image)
            .padTop(topPad)
            .size(800f, 300f);

        image.color.a = 0f;
        image.actions(Actions.fadeIn(1.5f));

        Vars.ui.menuGroup.addChild(table);
        table.toFront();
    }
    
    private boolean isNewHorizonEnabled(){
        if(Vars.mods == null) return false;

        for(var mod : Vars.mods.list()){
            if(mod == null || mod.meta == null) continue;
            if(!mod.enabled()) continue;

            String id = mod.meta.name == null ? "" : mod.meta.name.toLowerCase();
            String title = mod.meta.displayName == null ? "" : mod.meta.displayName.toLowerCase();

            // чаще всего id именно "new-horizon"
            if(id.equals("new-horizon")) return true;

            // запасной вариант, если id другой, но название содержит "new horizon"
            if(title.contains("new horizon") || title.contains("new-horizon")) return true;
        }
        return false;
    }

    private void fixNoctisPlanetVisual(){
        // ВАЖНО -- имя планеты берётся по internal name.
        // Если файл planets/noctis.hjson и у тебя mod name = starline-lab,
        // то чаще всего будет "starline-lab-noctis".
        Planet noctis = (Planet)Vars.content.getByName(ContentType.planet, "starline-lab-noctis");

        if(noctis == null){
            Log.err("[starline-lab] Planet not found: starline-lab-noctis");
            return;
        }

        // 1) Генератор и меши -- берём как у Серпуло, чтобы точно заработало.
        // Потом заменишь на свой генератор.
        noctis.generator = Planets.serpulo.generator;
        noctis.meshLoader = Planets.serpulo.meshLoader;
        noctis.cloudMeshLoader = Planets.serpulo.cloudMeshLoader;

        // 2) Убираем “свечение/атмосферу” сверху.
        noctis.hasAtmosphere = false;
        noctis.bloom = false;
        noctis.atmosphereRadIn = 0f;
        noctis.atmosphereRadOut = 0f;
        noctis.atmosphereColor = Color.clear;

        // 3) Принудительно пересобираем меш (иначе старый белый останется).
        noctis.reloadMesh();
    }
}

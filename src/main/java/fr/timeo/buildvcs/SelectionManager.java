package fr.timeo.buildvcs;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SelectionManager {
    private final Map<UUID,Selection> selections = new HashMap<>();

    public Selection getOrCreate(UUID uuid){
        Selection selection = selections.get(uuid);
        if (selection == null){
            selection = new Selection();
            selections.put(uuid, selection);
        }
        return selection;
    }

    public Selection get(UUID uuid){
        return selections.get(uuid);
    }

    public void delete(UUID uuid) {
        selections.remove(uuid);
        return ;
    }
}

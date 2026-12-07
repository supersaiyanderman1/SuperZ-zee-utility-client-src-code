package dev.superz.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final Map<String, Module> byId = new HashMap<>();
    private List<Module> enabledCache = List.of();
    private int revision;

    public ModuleManager() {
        Catalog.populate(this);
        refresh();
    }

    public void add(Module module) {
        modules.add(module);
        byId.put(module.id(), module);
    }

    /** Bumped whenever a module changes state, so renderers can reuse cached lists. */
    public void markDirty() {
        refresh();
    }

    private void refresh() {
        List<Module> enabled = new ArrayList<>();
        for (Module module : modules) {
            if (module.enabled()) enabled.add(module);
        }
        enabledCache = Collections.unmodifiableList(enabled);
        revision++;
    }

    public int revision() {
        return revision;
    }

    public List<Module> all() {
        return Collections.unmodifiableList(modules);
    }

    public List<Module> enabled() {
        return enabledCache;
    }

    public List<Module> in(Category category) {
        List<Module> result = new ArrayList<>();
        for (Module module : modules) {
            if (module.category() == category) result.add(module);
        }
        return result;
    }

    public Module find(String id) {
        return byId.get(id);
    }

    /** Cheap enabled check for per-frame renderers. */
    public boolean isEnabled(String id) {
        Module module = byId.get(id);
        return module != null && module.enabled();
    }

    public int count() {
        return modules.size();
    }
}

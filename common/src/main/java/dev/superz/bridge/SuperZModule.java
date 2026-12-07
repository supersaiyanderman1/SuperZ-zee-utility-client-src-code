package dev.superz.bridge;

import dev.superz.core.Category;
import dev.superz.core.Module;

/** A SuperZ module exposed inside Meteor Client's module system. */
public final class SuperZModule extends meteordevelopment.meteorclient.systems.modules.Module {
    private final Module source;

    public SuperZModule(Module source) {
        // Prefix avoids Meteor replacing its own built-in modules with the same name.
        super(category(source.category()), "sz_" + source.id(), source.description(), source.id());
        this.source = source;
    }

    public Module source() {
        return source;
    }

    @Override
    public void onActivate() {
        if (!source.enabled()) source.setEnabled(true);
    }

    @Override
    public void onDeactivate() {
        if (source.enabled()) source.setEnabled(false);
    }

    private static meteordevelopment.meteorclient.systems.modules.Category category(Category category) {
        return switch (category) {
            case COMBAT -> meteordevelopment.meteorclient.systems.modules.Categories.Combat;
            case MOVEMENT -> meteordevelopment.meteorclient.systems.modules.Categories.Movement;
            case RENDER -> meteordevelopment.meteorclient.systems.modules.Categories.Render;
            case PLAYER -> meteordevelopment.meteorclient.systems.modules.Categories.Player;
            case MISC -> meteordevelopment.meteorclient.systems.modules.Categories.Misc;
        };
    }
}

package sulcraft.qmkraft.compat.minecraft.v26_3.mixin;

import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.screens.ChatScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChatScreen.class)
public interface ChatScreenSuggestionsAccessor {

    @Accessor("commandSuggestions")
    CommandSuggestions qmkraft$commandSuggestions();
}

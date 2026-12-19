package dev.toka.anchor.command;

import cn.nukkit.Player;
import cn.nukkit.event.player.PlayerFormRespondedEvent;
import cn.nukkit.form.window.FormWindow;
import dev.toka.anchor.Main;
import dev.toka.anchor.upkeep.Cleaner;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import java.util.UUID;
import static org.mockito.Mockito.*;

public class AdminMenuPermissionTest {
    @Test public void revokedPermissionStopsAnOpenCleanupForm() throws Exception {
        exercise(false);
    }
    @Test public void anAuthorizedCleanupFormStillSaves() throws Exception {
        exercise(true);
    }
    private void exercise(boolean allowed) throws Exception {
        Main plugin = mock(Main.class, invocation -> invocation.getMethod().getName().equals("text")
                ? invocation.getArgument(1) : RETURNS_DEFAULTS.answer(invocation));
        when(plugin.cleaner()).thenReturn(mock(Cleaner.class));
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.hasPermission("tokaanchor.admin")).thenReturn(true);
        AdminMenu menu = new AdminMenu(plugin, null, null, null, null);
        var clean = AdminMenu.class.getDeclaredMethod("clean", Player.class);
        clean.setAccessible(true);
        clean.invoke(menu, player);
        var form = ArgumentCaptor.forClass(FormWindow.class);
        verify(player).showFormWindow(form.capture());
        when(player.hasPermission("tokaanchor.admin")).thenReturn(allowed);
        form.getValue().setResponse("[null,true,false,true,false,null,false]");
        menu.ui().responded(new PlayerFormRespondedEvent(player, 1, form.getValue()));
        if (allowed) verify(plugin).setCleanKinds(true, false, true, false);
        else verify(plugin, never()).setCleanKinds(anyBoolean(), anyBoolean(), anyBoolean(), anyBoolean());
    }
}

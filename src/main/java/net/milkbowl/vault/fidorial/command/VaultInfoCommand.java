package net.milkbowl.vault.fidorial.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.tree.LiteralCommandNode;
import fr.fidorial.command.CommandSource;
import fr.fidorial.service.ServiceRegistry;
import net.kyori.adventure.text.Component;
import net.milkbowl.vault.fidorial.VaultUnlockedFidorial;
import net.milkbowl.vault2.chat.ChatUnlocked;
import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.permission.PermissionUnlocked;
import net.milkbowl.vault2.protection.ProtectionUnlocked;

import java.util.List;
import java.util.function.Function;

import static fr.fidorial.command.Commands.literal;

public final class VaultInfoCommand {

  private final VaultUnlockedFidorial plugin;

  public VaultInfoCommand(final VaultUnlockedFidorial plugin) {
    this.plugin = plugin;
  }

  public LiteralCommandNode<CommandSource> create() {
    return literal("vault-info")
        .requires(source -> source.sender().hasPermission("vault.admin.info"))
        .executes(ctx -> {

          final ServiceRegistry services = plugin.context().services();
          final CommandSource source = ctx.getSource();

          reply(source, "[VaultUnlocked] Vault v" + plugin.context().meta().version() + " Information");
          show(source, "Economy", services.findAll(Economy.class), Economy::getName);
          show(source, "Permission", services.findAll(PermissionUnlocked.class), PermissionUnlocked::getName);
          show(source, "Chat", services.findAll(ChatUnlocked.class), ChatUnlocked::getName);
          show(source, "Protection", services.findAll(ProtectionUnlocked.class), ProtectionUnlocked::getName);

          return Command.SINGLE_SUCCESS;
        }).build();
  }

  private static <T> void show(final CommandSource sender, final String type, final List<T> providers, final Function<T, String> name) {

    final String active = (providers.isEmpty())? "None" : name.apply(providers.getFirst());
    final String candidates = providers.stream().map(name).reduce((a, b) -> a + ", " + b).orElse("");

    reply(sender, "[VaultUnlocked] " + type + ": " + active + ((candidates.isEmpty())? "" : " [" + candidates + "]"));
  }

  private static void reply(final CommandSource source, final String message) {

    source.sendMessage(Component.text(message));
  }
}

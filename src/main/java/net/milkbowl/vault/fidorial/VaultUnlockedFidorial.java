package net.milkbowl.vault.fidorial;

import fr.fidorial.plugin.Plugin;
import fr.fidorial.plugin.PluginContext;
import net.milkbowl.vault.fidorial.command.VaultInfoCommand;

public final class VaultUnlockedFidorial implements Plugin {

  private PluginContext context;

  @Override
  public void onLoad(final PluginContext context) {
    this.context = context;
  }

  @Override
  public void onEnable() {
    context.server().commands().register(context.meta(), new VaultInfoCommand(this).create());

    context.logger().info("VaultUnlocked Fidorial version {} enabled", context.meta().version());
  }

  @Override
  public void onDisable() {
    context.server().commands().unregisterNamespace(context.meta());
    context.services().unregisterAll(this);
  }

  public PluginContext context() {
    return context;
  }
}
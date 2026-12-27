package net.pistonmaster.pistonmotd.shared.config;

import de.exlll.configlib.Comment;
import de.exlll.configlib.Configuration;
import lombok.Getter;

import java.util.Map;

@Getter
@Configuration
public class PistonMOTDPluginConfig extends PistonMOTDBaseServerConfig {
  @Comment({"", "Advanced features and protocol-specific behavior."})
  private PluginAdvanced advanced = new PluginAdvanced();

  @Comment({"", "Check for updates on startup. Set to false to skip the release lookup."})
  private boolean updateChecking = true;

  @Getter
  @Configuration
  public static class PluginAdvanced extends Advanced {
    @Comment({
      "If activated the server will display a status per server address the request comes from.",
      "This is useful for servers that have multiple addresses and want to route traffic to another server.",
      "The default status is shown when the request doesn't come from the below addresses.",
      "All config options are available for the per domain status, but you have to add them below yourself.",
      "This is because this config would be too big if I added all available options for every example domain."
    })
    private PerDomainStatus perDomainStatus = new PerDomainStatus();

    @Getter
    @Configuration
    public static class PerDomainStatus {
      @Comment("Enables per-domain status overrides.")
      private boolean activated = false;

      @Comment("The per-domain overrides keyed by an arbitrary entry name.")
      private Map<String, PistonMOTDDomainConfig> domains = Map.of(
        "example", createExampleDomain1(),
        "example2", createExampleDomain2()
      );

      private static PistonMOTDDomainConfig createExampleDomain1() {
        return new PistonMOTDDomainConfig();
      }

      private static PistonMOTDDomainConfig createExampleDomain2() {
        return new PistonMOTDDomainConfig();
      }
    }
  }

  // Convenience accessor methods for plugin-specific settings
  public boolean isAdvancedPerDomainStatusActivated() {
    return getAdvanced().getPerDomainStatus().isActivated();
  }

  public Map<String, PistonMOTDDomainConfig> getAdvancedPerDomainStatusDomains() {
    return getAdvanced().getPerDomainStatus().getDomains();
  }
}

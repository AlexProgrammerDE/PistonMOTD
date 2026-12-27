package net.pistonmaster.pistonmotd.shared;

import net.pistonmaster.pistonmotd.shared.config.PistonMOTDPluginConfig;
import net.pistonmaster.pistonmotd.shared.utils.PMUnsupportedConfigException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StatusPingHandlerTest {
  private static final String VERSION = "<yellow><bold>Text</bold></yellow><white>WithNoSpace</white>";
  private final PistonStatusPing ping = mock(PistonStatusPing.class);

  private void apply(String version) {
    var plugin = new PistonMOTDPlugin(mock(PistonMOTDPlatform.class));
    var config = mock(PistonMOTDPluginConfig.class);
    when(config.isVersionNameActivated()).thenReturn(true);
    when(config.getVersionNameText()).thenReturn(version);
    plugin.getConfig().set(config);
    new StatusPingHandler(plugin).handle(ping);
  }

  @ParameterizedTest
  @ValueSource(ints = {47, 107, 210, 315, 340})
  void resetsBoldBeforeEachLegacyColorChange(int protocol) throws PMUnsupportedConfigException {
    when(ping.getClientProtocol()).thenReturn(protocol);
    apply(VERSION + VERSION);
    verify(ping).setVersionName("§e§lText§r§fWithNoSpace§e§lText§r§fWithNoSpace");
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, 393, 735, 770})
  void keepsStandardSerializationForOtherClients(int protocol) throws PMUnsupportedConfigException {
    when(ping.getClientProtocol()).thenReturn(protocol);
    apply(VERSION);
    verify(ping).setVersionName("§e§lText§fWithNoSpace");
  }

  @Test
  void stillSetsTheNameWhenThePlatformHidesTheProtocol() throws PMUnsupportedConfigException {
    when(ping.getClientProtocol()).thenThrow(new PMUnsupportedConfigException("unknown protocol"));
    apply(VERSION);
    verify(ping).setVersionName("§e§lText§fWithNoSpace");
  }

  @Test
  void preservesExplicitResetsAndOrdinaryColorChanges() throws PMUnsupportedConfigException {
    when(ping.getClientProtocol()).thenReturn(47);
    apply("<yellow>One</yellow><blue>Two</blue><bold>Three</bold>Four");
    verify(ping).setVersionName("§eOne§9Two§r§lThree§rFour");
  }
}

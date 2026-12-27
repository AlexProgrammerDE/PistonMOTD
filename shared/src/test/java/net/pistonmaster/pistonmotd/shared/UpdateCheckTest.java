package net.pistonmaster.pistonmotd.shared;

import net.pistonmaster.pistonmotd.shared.config.PistonMOTDPluginConfig;
import net.pistonmaster.pistonutils.update.GitHubUpdateChecker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UpdateCheckTest {
  private final PistonMOTDPlatform platform = mock(PistonMOTDPlatform.class);
  private final PistonMOTDPlugin plugin = new PistonMOTDPlugin(platform);

  @Test
  void disabledCheckSkipsTheLookupOnEveryPlatform() {
    plugin.getConfig().set(mock(PistonMOTDPluginConfig.class));
    try (var checks = mockConstruction(GitHubUpdateChecker.class)) {
      plugin.checkUpdate();
      assertTrue(checks.constructed().isEmpty());
      verifyNoInteractions(platform);
    }
  }

  @Test
  void malformedReleaseDoesNotStopStartup() {
    var failure = new StringIndexOutOfBoundsException("No version digits");
    try (var checks = mockConstruction(GitHubUpdateChecker.class, (checker, context) ->
      when(checker.getVersion(anyString())).thenThrow(failure))) {
      plugin.checkUpdate();
      verify(platform).error("Could not check for updates!", failure);
    }
  }
}

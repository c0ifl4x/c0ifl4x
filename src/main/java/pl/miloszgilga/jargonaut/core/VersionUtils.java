package pl.miloszgilga.jargonaut.core;

public class VersionUtils {
  private VersionUtils() {
  }

  public static String getJarVersion(boolean withVPrefix) {
    final String jarVersion = VersionUtils.class.getPackage().getImplementationVersion();
    if (jarVersion == null) {
      return "unknown";
    }
    if (!withVPrefix) {
      return jarVersion;
    }
    return "v" + jarVersion;
  }

  public static String getJarVersion() {
    return getJarVersion(true);
  }
}

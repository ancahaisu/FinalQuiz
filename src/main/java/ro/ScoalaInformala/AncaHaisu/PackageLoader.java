package ro.ScoalaInformala.AncaHaisu;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class PackageLoader {
  public List<Package> load(String resourceName) throws IOException {
    InputStream input = PackageLoader.class.getClassLoader().getResourceAsStream(resourceName);
    if (input == null) {
      throw new IOException("Classpath resource not found: " + resourceName);
    }
    List<Package> packages = new ArrayList<>();
    try (BufferedReader reader =
        new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
      String line;
      int lineNumber = 0;
      while ((line = reader.readLine()) != null) {
        lineNumber++;
        line = line.trim();
        if (line.isEmpty()) continue;
        String[] fields = line.split(",", -1);
        if (fields.length != 4) {
          throw new IOException("Invalid data at line " + lineNumber + ": " + line);
        }
        try {
          packages.add(parsePackage(fields));
        } catch (RuntimeException e) {
          throw new IOException("Invalid data at line " + lineNumber + ": " + line, e);
        }
      }
    }
    return packages;
  }

  private Package parsePackage(String[] fields) {
    return new Package(
        fields[0].trim(),
        Integer.parseInt(fields[1].trim()),
        Integer.parseInt(fields[2].trim()),
        LocalDate.parse(fields[3].trim()));
  }
}

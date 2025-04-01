package tomasz.test.services;

import org.springframework.stereotype.Service;
import tomasz.test.formatters.TagFormatter;

@Service
public class TagFormatterService {

  private final TagFormatter formatter;

  public TagFormatterService() {
    this.formatter = new TagFormatter();
  }

  // Delegate method to the actual formatter
  public String formatContent(String content) {
    return formatter.formatContent(content);
  }
}

package tomasz.test.services;

import org.springframework.stereotype.Service;
import tomasz.test.formatters.CommentFormatter;

@Service
public class CommentFormatterService {

  private final CommentFormatter formatter;

  public CommentFormatterService() {
    this.formatter = new CommentFormatter();
  }

  // Delegate method to the actual formatter
  public String formatContent(String content) {
    return formatter.formatContent(content);
  }
}

package tomasz.test.services.impl;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.interpreter.query.QueryParser;
import tomasz.test.models.post.Post;
import tomasz.test.models.user.User;
import tomasz.test.repositories.post.PostRepository;

import java.util.List;

//t8 zasady1 - Parameterized content filter implementation that combines both strict and lenient approaches
@Service
public class ParameterizedContentFilterServiceImpl extends ContentFilterServiceImpl {

  public enum FilterLevel {
    STRICT, // Rygorystyczne filtrowanie
    STANDARD, // Standardowe filtrowanie
    LENIENT // Łagodne filtrowanie
  }

  @Getter
  @Setter
  private FilterLevel filterLevel = FilterLevel.STANDARD;

  public ParameterizedContentFilterServiceImpl(PostRepository postRepository, QueryParser queryParser) {
    super(postRepository, queryParser);
  }

  @Override
  protected Expression createFilterExpression(User user) {
    String userQuery = user.getContentFilterQuery();

    // Modyfikuj zapytanie w zależności od poziomu rygorystyczności
    switch (filterLevel) {
      case STRICT:
        // Dodanie dodatkowych kryteriów filtrowania dla rygorystycznego trybu
        return queryParser.parse(userQuery + " AND !category:adult");

      case LENIENT:
        // Złagodzenie kryteriów dla trybu łagodnego
        return queryParser.parse(userQuery.replace("AND", "OR"));

      case STANDARD:
      default:
        // Standardowe zachowanie
        return queryParser.parse(userQuery);
    }
  }

  @Override
  protected boolean shouldIncludePost(List<Post> result, Post post) {
    // Dodatkowe sprawdzanie dla trybu rygorystycznego
    if (filterLevel == FilterLevel.STRICT) {
      if (post.getTitle().toLowerCase().contains("explicit") ||
          post.getContent().toLowerCase().contains("explicit")) {
        return false;
      }
    }

    // Dla trybu łagodnego zawsze zwracamy true
    if (filterLevel == FilterLevel.LENIENT) {
      return true;
    }

    // Standardowe zachowanie
    return !result.isEmpty();
  }
}
// end t8 zasady1

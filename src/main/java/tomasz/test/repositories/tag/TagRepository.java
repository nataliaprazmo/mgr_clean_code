package tomasz.test.repositories.tag;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tomasz.test.models.tag.Tag;
import tomasz.test.models.tag.TagComponent;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<TagComponent, Long> {
    Optional<Tag> findTagByName(String name);

    List<TagComponent> findByNameContainingIgnoreCase(String name);

    boolean existsByName(String name);

    //    for L3 flyweight
    @Query("SELECT t FROM Tag t")
    List<Tag> findAllTags();
}

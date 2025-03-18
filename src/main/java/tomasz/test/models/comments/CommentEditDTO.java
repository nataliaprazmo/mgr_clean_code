package tomasz.test.models.comments;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentEditDTO {
    @NotBlank(message = "Content cannot be empty")
    private String content;
}

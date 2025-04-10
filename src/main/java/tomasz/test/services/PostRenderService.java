package tomasz.test.services;

import org.springframework.stereotype.Service;
import tomasz.test.models.post.Post;
import tomasz.test.renderers.ContentRenderer;
import tomasz.test.renderers.PostRenderer;
import tomasz.test.renderers.SanitizedHtmlRenderer;

import java.util.List;

/**
 * Service responsible for rendering posts for display
 * Encapsulates the Bridge pattern usage with renderers
 */
@Service
public class PostRenderService {
    
    /**
     * Apply preview formatting to a list of posts
     * @param posts List of posts to format
     * @param previewLength Length of the preview text
     * @return The same list with formatted content
     */
    public List<Post> formatPostsForPreview(List<Post> posts, int previewLength) {
        // usage L2 Bridge - Using bridge pattern for rendering
        PostRenderer renderer = new PostRenderer(new SanitizedHtmlRenderer());
        
        posts.forEach(post -> {
            String preview = renderer.renderExcerpt(post.getContent(), previewLength);
            post.setContent(preview);
        });
        
        return posts;
    }
    
    /**
     * Formats a single post's content with markdown and sanitization
     * @param post Post to format
     * @return Formatted content string
     */
    public String formatPostContent(Post post) {
        // Create a renderer using the bridge pattern
        ContentRenderer renderer = new PostRenderer(new SanitizedHtmlRenderer());
        return renderer.render(post.getContent());
    }
}
package tomasz.test.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tomasz.test.models.post.Post;
import tomasz.test.renderers.PostRenderer;
import tomasz.test.renderers.SanitizedHtmlRenderer;
import tomasz.test.services.CategoryService;
import tomasz.test.services.SearchService;

import java.util.List;

// usage L4 interpreter
@Controller
@RequiredArgsConstructor
@RequestMapping("/search")
public class SearchController {
    private final SearchService searchService;
    private final CategoryService categoryService;

    @GetMapping
    public String searchPosts(@RequestParam(required = false) String query, Model model) {
        List<Post> posts;

        if (query != null && !query.trim().isEmpty()) {
            posts = searchService.search(query);
            model.addAttribute("searchQuery", query);
        } else {
            posts = searchService.search(null);
        }

        //    usage L2 bridge
        PostRenderer renderer = new PostRenderer(new SanitizedHtmlRenderer());
        posts.forEach(post -> {
            String preview = renderer.renderExcerpt(post.getContent(), 100);
            post.setContent(preview);
        });

        model.addAttribute("posts", posts);
        model.addAttribute("categories", categoryService.findAll());

        return "search/search-results";
    }
}

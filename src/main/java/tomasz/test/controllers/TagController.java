package tomasz.test.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import tomasz.test.models.post.Post;
import tomasz.test.models.tags.Tag;
import tomasz.test.models.tags.TagComponent;
import tomasz.test.services.PostService;
import tomasz.test.services.TagService;
import tomasz.test.services.TagFormatterService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final PostService postService;
    private final TagService tagService;
    private final TagFormatterService tagFormatter; // Changed from TagFormatter

    @GetMapping
    public String listAllTags(Model model) {
        List<TagComponent> tags = tagService.getAllTags();
        model.addAttribute("tags", tags);
        return "tags/list";
    }

    @GetMapping("/search")
    public String searchTags(@RequestParam String query, Model model) {
        List<TagComponent> tags = tagService.searchTags(query);
        model.addAttribute("tags", tags);
        model.addAttribute("query", query);
        return "tags/list";
    }

    @GetMapping("/{tagId}")
    public String viewTagDetails(@PathVariable Long tagId, Model model) {
        TagComponent tag = tagService.getTagById(tagId);
        List<Post> posts = tagService.getPostsByTag(tagId);

        model.addAttribute("tag", tag);
        model.addAttribute("posts", posts);

        return "tags/details";
    }

    @GetMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String showCreateTagForm() {
        return "tags/create";
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public String createTag(@RequestParam String name, @RequestParam(required = false) String description) {
        // usage L5 Template 2
        // Formatowanie nazwy tagu przed zapisaniem
        String formattedName = tagFormatter.formatContent(name);

        if (description != null && !description.isEmpty()) {
            tagService.createTagGroup(formattedName, description);
        } else {
            tagService.createTag(formattedName);
        }
        return "redirect:/tags";
    }

    @PostMapping("/{tagId}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteTag(@PathVariable Long tagId) {
        tagService.deleteTag(tagId);
        return "redirect:/tags";
    }

    @PostMapping("/group/{groupId}/add/{tagId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> addTagToGroup(@PathVariable Long groupId, @PathVariable Long tagId) {
        tagService.addTagToGroup(tagId, groupId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/group/{groupId}/remove/{tagId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> removeTagFromGroup(@PathVariable Long groupId, @PathVariable Long tagId) {
        tagService.removeTagFromGroup(tagId, groupId);
        return ResponseEntity.ok().build();
    }

    // Post tag management endpoints
    @PostMapping("/post/{postId}/add/{tagId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> addTagToPost(@PathVariable Long postId, @PathVariable Long tagId) {
        tagService.addTagToPost(postId, tagId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/post/{postId}/remove/{tagId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> removeTagFromPost(@PathVariable Long postId, @PathVariable Long tagId) {
        tagService.removeTagFromPost(postId, tagId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<Set<Tag>> getTagsForPost(@PathVariable Long postId) {
        Set<Tag> tags = tagService.getTagsForPost(postId);
        return ResponseEntity.ok(tags);
    }

    // usage L3 flyweight
    @PostMapping("/post/{postId}/update")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String updatePostTags(
            @PathVariable Long postId,
            @RequestParam(value = "tagNames", required = false) Set<String> tagNames) {

        if (tagNames != null && !tagNames.isEmpty()) {
            postService.updatePostTags(postId, tagNames);
        } else {
            Set<Tag> existingTags = tagService.getTagsForPost(postId);
            for (Tag tag : existingTags) {
                tagService.removeTagFromPost(postId, tag.getId());
            }
        }

        return "redirect:/posts/" + postId;
    }

    // usage L3 flyweight
    @PostMapping("/batch")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<Set<Tag>> getOrCreateTags(@RequestBody Set<String> tagNames) {
        Set<Tag> tags = tagService.getOrCreateTags(tagNames);
        return ResponseEntity.ok(tags);
    }

    // usage L3 flyweight
    @GetMapping("/pool-stats")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTagPoolStats() {
        int poolSize = tagService.getTagPoolSize();

        Map<String, Object> stats = new HashMap<>();
        stats.put("poolSize", poolSize);
        stats.put("totalTags", tagService.getAllTags().size());
        return ResponseEntity.ok(stats);
    }
}

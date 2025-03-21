package tomasz.test.models.tags;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tomasz.test.services.TagService;

// usage L3 flyweight
@Component
@RequiredArgsConstructor
@Slf4j
public class TagPoolInitializer {

    private final TagService tagService;

    @EventListener(ApplicationReadyEvent.class)
    public void initTagPool() {
        tagService.initializeTagPool();
    }
}
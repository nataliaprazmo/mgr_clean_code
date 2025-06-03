package tomasz.test.decorators;

import java.util.HashMap;
import java.util.Map;

//start L2 Decorator 5
//Konkretny Dekorator - Konwertuje skróty emoji na rzeczywiste emoji
//Ten dekorator zamienia skróty emoji na encje HTML emoji
public class EmojiDecorator extends BasePostContentDecorator {
    // T9 wyeliminowanie magicznej liczby - rozmiar początkowy mapy emoji
    private static final int INITIAL_EMOJI_MAP_CAPACITY = 10;
    private final Map<String, String> emojiMap;

    public EmojiDecorator(PostContentFormatter formatter) {
        super(formatter);
        emojiMap = initializeEmojiMap();
    }

    @Override
    public String format(String content) {
        String formattedContent = super.format(content);
        return replaceEmojis(formattedContent);
    }

    private String replaceEmojis(String content) {
        String result = content;
        for (Map.Entry<String, String> entry : emojiMap.entrySet()) {
            result = result.replace(entry.getKey(), entry.getValue());
        }
        return result;
    }

    private Map<String, String> initializeEmojiMap() {
//        Map<String, String> map = new HashMap<>(10);
        Map<String, String> map = new HashMap<>(INITIAL_EMOJI_MAP_CAPACITY);
        // Popularne skróty emoji i ich reprezentacje HTML
        map.put(":smile:", "😊");
        map.put(":laughing:", "😆");
        map.put(":thumbsup:", "👍");
        map.put(":thumbsdown:", "👎");
        map.put(":heart:", "❤️");
        map.put(":check:", "✅");
        map.put(":x:", "❌");
        map.put(":star:", "⭐");
        map.put(":fire:", "🔥");
        map.put(":warning:", "⚠️");
        return map;
    }
}
// Koniec, L2 Decorator 5

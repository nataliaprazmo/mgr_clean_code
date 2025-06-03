package tomasz.test.services;

import tomasz.test.models.Like;

// t7 zasady2: Interfejs do przetwarzania różnych typów reakcji/polubień
public interface ReactionProcessor {
  /**
   * Przetwarza reakcję użytkownika
   * 
   * @param like Obiekt reprezentujący reakcję
   * @return Zapisana reakcja lub null jeśli reakcja została usunięta
   */
  Like processReaction(Like like);

  /**
   * Sprawdza czy procesor obsługuje dany typ reakcji
   * 
   * @param isLike Czy reakcja jest typu "polubienie" (true) czy "niepolubienie"
   *               (false)
   * @return true jeśli procesor obsługuje dany typ reakcji
   */
  boolean canProcess(boolean isLike);
}
// end t7 zasady2
